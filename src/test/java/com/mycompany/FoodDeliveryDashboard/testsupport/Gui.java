package com.mycompany.FoodDeliveryDashboard.testsupport;

import javax.swing.AbstractButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.text.JTextComponent;
import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.awt.Window;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assumptions.assumeFalse;

/**
 * Small toolkit for testing the Swing screens.
 *
 * <ul>
 *   <li>Every modal dialog (for example a {@link JOptionPane} message) is closed automatically
 *       and its text is recorded, so tests never block and can check what the user would see.</li>
 *   <li>Confirmation dialogs are answered with "Yes" by default ({@link #answerYes}).</li>
 *   <li>Private NetBeans components (jButton1, jTextField1, ...) are read by reflection.</li>
 * </ul>
 *
 * GUI tests need a display. On GitHub Actions they run under a virtual display (xvfb).
 */
public final class Gui {

    private static final List<String> MESSAGES = Collections.synchronizedList(new ArrayList<String>());
    private static volatile boolean answerYes = true;
    private static volatile String nextInput;
    private static Thread closer;

    private Gui() {
    }

    /** Skips GUI tests when there is no screen (for example a plain headless server). */
    public static void assumeDisplay() {
        assumeFalse(GraphicsEnvironment.isHeadless(), "Skipped: GUI tests need a display (use xvfb-run).");
        startDialogCloser();
    }

    /** Whether confirmation dialogs should be answered "Yes" (true) or "No" (false). */
    public static void answerYes(boolean yes) {
        answerYes = yes;
    }

    /** Text typed into the next input dialog (JOptionPane.showInputDialog). */
    public static void nextInput(String text) {
        nextInput = text;
    }

    /** Messages shown in dialogs since the last {@link #clearMessages()}. */
    public static List<String> messages() {
        synchronized (MESSAGES) {
            return new ArrayList<String>(MESSAGES);
        }
    }

    public static void clearMessages() {
        MESSAGES.clear();
        answerYes = true;
        nextInput = null;
    }

    /** True when any shown dialog contained the given text. */
    public static boolean shown(String text) {
        for (String message : messages()) {
            if (message.contains(text)) {
                return true;
            }
        }
        return false;
    }

    private static synchronized void startDialogCloser() {
        if (closer != null) {
            return;
        }
        closer = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(40);
                    SwingUtilities.invokeAndWait(Gui::closeDialogs);
                } catch (InterruptedException ex) {
                    return;
                } catch (Exception ignored) {
                    // keep closing dialogs
                }
            }
        }, "dialog-closer");
        closer.setDaemon(true);
        closer.start();
    }

    private static void closeDialogs() {
        for (Window window : Window.getWindows()) {
            if (window instanceof JDialog && window.isShowing() && ((JDialog) window).isModal()) {
                JDialog dialog = (JDialog) window;
                JOptionPane pane = find(dialog, JOptionPane.class);
                if (pane != null) {
                    MESSAGES.add(String.valueOf(pane.getMessage()));
                    if (pane.getWantsInput()) {
                        pane.setInputValue(nextInput == null ? JOptionPane.UNINITIALIZED_VALUE : nextInput);
                    }
                    Object[] options = pane.getOptions();
                    if (options != null && options.length > 0) {
                        pane.setValue(answerYes ? options[0] : options[options.length - 1]);
                    } else {
                        pane.setValue(answerYes ? JOptionPane.YES_OPTION : JOptionPane.NO_OPTION);
                    }
                } else {
                    MESSAGES.add("[dialog] " + dialog.getTitle());
                }
                dialog.dispose();
            }
        }
    }

    /** Closes every open window. Call it after each GUI test. */
    public static void disposeAll() {
        onEdt(() -> {
            for (Window window : Window.getWindows()) {
                window.dispose();
            }
        });
    }

    /** Runs code on the Swing thread and waits for it. */
    public static void onEdt(Runnable action) {
        if (SwingUtilities.isEventDispatchThread()) {
            action.run();
            return;
        }
        AtomicReference<Throwable> error = new AtomicReference<Throwable>();
        try {
            SwingUtilities.invokeAndWait(() -> {
                try {
                    action.run();
                } catch (Throwable t) {
                    error.set(t);
                }
            });
        } catch (Exception ex) {
            throw new IllegalStateException(ex);
        }
        if (error.get() instanceof RuntimeException) {
            throw (RuntimeException) error.get();
        }
        if (error.get() instanceof Error) {
            throw (Error) error.get();
        }
        if (error.get() != null) {
            throw new IllegalStateException(error.get());
        }
    }

    /** Creates a component on the Swing thread. */
    public static <T> T create(Callable<T> factory) {
        AtomicReference<T> result = new AtomicReference<T>();
        onEdt(() -> {
            try {
                result.set(factory.call());
            } catch (RuntimeException ex) {
                throw ex;
            } catch (Exception ex) {
                throw new IllegalStateException(ex);
            }
        });
        return result.get();
    }

    /** Reads a private field (for example "jButton1") from a screen. */
    @SuppressWarnings("unchecked")
    public static <T> T field(Object owner, String name) {
        Class<?> type = owner.getClass();
        while (type != null) {
            try {
                Field field = type.getDeclaredField(name);
                field.setAccessible(true);
                return (T) field.get(owner);
            } catch (NoSuchFieldException ex) {
                type = type.getSuperclass();
            } catch (IllegalAccessException ex) {
                throw new IllegalStateException(ex);
            }
        }
        throw new IllegalArgumentException("No field " + name + " in " + owner.getClass().getSimpleName());
    }

    /** Calls a private method of a screen (used for handlers that have no button). */
    public static Object call(Object owner, String name, Object... args) {
        AtomicReference<Object> result = new AtomicReference<Object>();
        onEdt(() -> {
            Class<?> type = owner.getClass();
            while (type != null) {
                for (Method method : type.getDeclaredMethods()) {
                    if (method.getName().equals(name) && method.getParameterCount() == args.length) {
                        try {
                            method.setAccessible(true);
                            result.set(method.invoke(owner, args));
                            return;
                        } catch (Exception ex) {
                            Throwable cause = ex.getCause() == null ? ex : ex.getCause();
                            if (cause instanceof RuntimeException) {
                                throw (RuntimeException) cause;
                            }
                            throw new IllegalStateException(cause);
                        }
                    }
                }
                type = type.getSuperclass();
            }
            throw new IllegalArgumentException("No method " + name + " in " + owner.getClass().getSimpleName());
        });
        return result.get();
    }

    /** Clicks a button on the Swing thread. */
    public static void click(AbstractButton button) {
        onEdt(button::doClick);
    }

    /** Clicks the private button field with the given name. */
    public static void click(Object owner, String buttonField) {
        click((AbstractButton) field(owner, buttonField));
    }

    /** Types text into the private text field with the given name. */
    public static void type(Object owner, String textField, String text) {
        JTextComponent component = field(owner, textField);
        onEdt(() -> component.setText(text));
    }

    /** Selects an item in the private combo box with the given name. */
    public static void select(Object owner, String comboField, Object item) {
        JComboBox<?> combo = field(owner, comboField);
        onEdt(() -> combo.setSelectedItem(item));
    }

    /** Selects a row in the private table with the given name. */
    public static void selectRow(Object owner, String tableField, int row) {
        JTable table = field(owner, tableField);
        onEdt(() -> table.setRowSelectionInterval(row, row));
    }

    /** Finds the first component of a type inside a container (depth first). */
    public static <T extends Component> T find(Container root, Class<T> type) {
        List<T> all = findAll(root, type);
        return all.isEmpty() ? null : all.get(0);
    }

    /** Finds all components of a type inside a container. */
    public static <T extends Component> List<T> findAll(Container root, Class<T> type) {
        List<T> result = new ArrayList<T>();
        collect(root, type, result);
        return result;
    }

    private static <T extends Component> void collect(Container root, Class<T> type, List<T> result) {
        for (Component child : root.getComponents()) {
            if (type.isInstance(child)) {
                result.add(type.cast(child));
            }
            if (child instanceof Container) {
                collect((Container) child, type, result);
            }
        }
    }

    /** Finds a button (or menu item) by its text. */
    public static AbstractButton button(Container root, String text) {
        for (AbstractButton button : findAll(root, AbstractButton.class)) {
            if (text.equals(button.getText()) || (button.getText() != null && button.getText().trim().equals(text))) {
                return button;
            }
        }
        throw new IllegalArgumentException("No button '" + text + "'");
    }

    /** All texts of the labels inside a container (useful for assertions). */
    public static String labelsText(Container root) {
        StringBuilder text = new StringBuilder();
        for (JLabel label : findAll(root, JLabel.class)) {
            text.append(label.getText()).append('\n');
        }
        return text.toString();
    }

    /** Returns the open frames whose class has the given simple name. */
    public static List<Window> openWindows(String simpleClassName) {
        List<Window> result = new ArrayList<Window>();
        for (Window window : Window.getWindows()) {
            if (window.isDisplayable() && window.getClass().getSimpleName().equals(simpleClassName)) {
                result.add(window);
            }
        }
        return result;
    }

    /** Waits until background work (SwingWorker) has updated the screen. */
    public static void waitFor(java.util.function.BooleanSupplier condition, long timeoutMillis) {
        long end = System.currentTimeMillis() + timeoutMillis;
        while (System.currentTimeMillis() < end) {
            final boolean[] ok = new boolean[1];
            onEdt(() -> ok[0] = condition.getAsBoolean());
            if (ok[0]) {
                return;
            }
            try {
                Thread.sleep(30);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }

    /** Lets pending Swing events run. */
    public static void flush() {
        onEdt(() -> { });
    }

    /**
     * Smoke-tests a screen: for every given value it fills all text fields with that value,
     * selects the first row of every table, tries every combo-box item and clicks every
     * enabled button. Dialogs are closed automatically. "Back"/"Logout" buttons are clicked last.
     * Buttons that would open a real web browser are skipped when a desktop browser exists.
     */
    public static void explore(Container root, String... fieldValues) {
        for (String value : fieldValues) {
            onEdt(() -> {
                for (JTextComponent field : findAll(root, JTextComponent.class)) {
                    if (field.isEditable() && field.isEnabled() && !insideControl(field)) {
                        field.setText(value);
                    }
                }
                for (JComboBox<?> combo : findAll(root, JComboBox.class)) {
                    for (int i = combo.getItemCount() - 1; i >= 0; i--) {
                        combo.setSelectedIndex(i);
                    }
                }
            });
            List<AbstractButton> buttons = findAll(root, AbstractButton.class);
            List<AbstractButton> last = new ArrayList<AbstractButton>();
            for (AbstractButton button : buttons) {
                if (isLeaving(button)) {
                    last.add(button);
                } else {
                    clickIfUsable(root, button);
                }
            }
            if (value.equals(fieldValues[fieldValues.length - 1])) {
                for (AbstractButton button : last) {
                    clickIfUsable(root, button);
                }
            }
        }
    }

    private static boolean isLeaving(AbstractButton button) {
        String text = button.getText() == null ? "" : button.getText().trim().toLowerCase();
        return text.equals("back") || text.contains("logout") || text.contains("log out") || text.equals("exit");
    }

    private static void clickIfUsable(Container root, AbstractButton button) {
        String text = button.getText() == null ? "" : button.getText().toLowerCase();
        boolean opensBrowser = text.contains("map");
        boolean browserAvailable = java.awt.Desktop.isDesktopSupported()
                && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.BROWSE);
        if (insideControl(button) || (opensBrowser && browserAvailable)) {
            return;
        }
        final boolean[] usable = new boolean[1];
        onEdt(() -> {
            usable[0] = button.isShowing() && button.isEnabled();
            for (JTable table : findAll(root, JTable.class)) {
                if (table.getRowCount() > 0 && table.getSelectedRow() < 0) {
                    table.setRowSelectionInterval(0, 0);
                }
            }
        });
        if (usable[0]) {
            try {
                click(button);
            } catch (RuntimeException ex) {
                MESSAGES.add("[exception] " + ex);
            }
        }
    }

    /** Buttons and fields that belong to a combo box or date chooser are left alone. */
    private static boolean insideControl(Component component) {
        Container parent = component.getParent();
        while (parent != null) {
            if (parent instanceof JComboBox || parent.getClass().getName().startsWith("com.toedter")) {
                return true;
            }
            parent = parent.getParent();
        }
        return false;
    }

    /** Shows a panel inside a new visible frame (panels must be on screen to be clicked). */
    public static javax.swing.JFrame show(javax.swing.JComponent panel) {
        return create(() -> {
            javax.swing.JFrame frame = new javax.swing.JFrame("test");
            frame.setContentPane(panel);
            frame.pack();
            frame.setVisible(true);
            return frame;
        });
    }

    /** Makes a window visible on the Swing thread and returns it. */
    public static <T extends Window> T visible(T window) {
        onEdt(() -> window.setVisible(true));
        return window;
    }

    /** Owner frame helper for screens that need a parent. */
    public static Frame anyFrame() {
        for (Frame frame : Frame.getFrames()) {
            if (frame.isDisplayable()) {
                return frame;
            }
        }
        return null;
    }
}
