package com.mycompany.FoodDeliveryDashboard.presentation;

import com.mycompany.FoodDeliveryDashboard.application.services.AuthenticationService;
import com.mycompany.FoodDeliveryDashboard.application.services.UserProfileService;
import com.mycompany.FoodDeliveryDashboard.application.session.UserSession;
import com.mycompany.FoodDeliveryDashboard.domain.entities.AuthenticatedUser;
import com.mycompany.FoodDeliveryDashboard.domain.exceptions.AccountInactiveException;
import com.mycompany.FoodDeliveryDashboard.infrastructure.ApplicationFactory;
import com.mycompany.FoodDeliveryDashboard.testsupport.Gui;
import com.mycompany.FoodDeliveryDashboard.testsupport.TestDatabase;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * GUI tests for the login screen ({@link Start}) and the dashboard ({@link Home_Page}).
 * They use the real services with the PostgreSQL test database and a (virtual) display.
 */
class LoginAndHomeGuiTest {

    private Start login;

    @BeforeEach
    void setUp() {
        Gui.assumeDisplay();
        TestDatabase.resetAndSeed();
        Gui.clearMessages();
        login = Gui.visible(Gui.create(() -> new Start(ApplicationFactory.createAuthenticationService())));
    }

    @AfterEach
    void tearDown() {
        Gui.disposeAll();
        UserSession.clear();
    }

    private void loginWith(String email, String password) {
        Gui.type(login, "jTextField1", email);
        Gui.type(login, "jPasswordField1", password);
        Gui.click(login, "jButton1");
    }

    @Test
    void constructorsValidateServices() {
        assertThrows(IllegalArgumentException.class, () -> new Start(null));
        assertThrows(IllegalArgumentException.class,
                () -> new Home_Page(null, null, mock(UserProfileService.class)));
        assertThrows(IllegalArgumentException.class,
                () -> new Home_Page(null, new AuthenticatedUser(1, "ADMIN", "EMPLOYEE"), null));
        Gui.create(Start::new).dispose();
    }

    @Test
    void emptyFieldsShowWarning() {
        loginWith("", "");

        assertTrue(Gui.shown("Please enter both email and password."));
    }

    @Test
    void wrongEmailAndPasswordAreReported() {
        loginWith("nobody@food.com", "whatever1");
        assertTrue(Gui.shown("No account was found"));

        loginWith(TestDatabase.ADMIN_EMAIL, "wrong-password");
        assertTrue(Gui.shown("The password you entered is incorrect."));
    }

    @Test
    void inactiveAccountIsRejected() {
        loginWith(TestDatabase.INACTIVE_CUSTOMER_EMAIL, TestDatabase.CUSTOMER_PASSWORD);

        assertTrue(Gui.shown("inactive"));
        assertFalse(UserSession.isLoggedIn());
    }

    @Test
    void otherErrorsShowFriendlyMessages() {
        AuthenticationService service = mock(AuthenticationService.class);
        Start screen = Gui.visible(Gui.create(() -> new Start(service)));
        Gui.type(screen, "jTextField1", "a@b.com");
        Gui.type(screen, "jPasswordField1", "x");

        doThrow(new AccountInactiveException("Inactive!")).when(service).login(anyString(), anyString());
        Gui.click(screen, "jButton1");
        doThrow(new IllegalArgumentException("Bad input")).when(service).login(anyString(), anyString());
        Gui.click(screen, "jButton1");
        doThrow(new IllegalStateException("DB down")).when(service).login(anyString(), anyString());
        Gui.click(screen, "jButton1");
        doThrow(new UnsupportedOperationException("??")).when(service).login(anyString(), anyString());
        Gui.click(screen, "jButton1");

        assertTrue(Gui.shown("Inactive!"));
        assertTrue(Gui.shown("Bad input"));
        assertTrue(Gui.shown("System Error: DB down"));
        assertTrue(Gui.shown("An unexpected error occurred"));
    }

    @Test
    void showPasswordCheckboxAndEnterKey() {
        JCheckBox show = Gui.field(login, "jCheckBox1");
        JPasswordField password = Gui.field(login, "jPasswordField1");

        Gui.click(show);
        assertEquals((char) 0, password.getEchoChar());
        Gui.click(show);
        assertTrue(password.getEchoChar() != 0);

        Gui.onEdt(() -> ((JTextField) Gui.field(login, "jTextField1")).postActionEvent());
        Gui.onEdt(password::postActionEvent);
        assertTrue(Gui.shown("Please enter both email and password."));
    }

    @Test
    void adminLoginOpensDashboardWithAllSections() {
        loginWith(TestDatabase.ADMIN_EMAIL, TestDatabase.ADMIN_PASSWORD);

        assertTrue(UserSession.isAdmin());
        Home_Page home = (Home_Page) Gui.openWindows("Home_Page").get(0);
        assertEquals("Welcome, Sara Admin", ((JLabel) Gui.field(home, "jLabel7")).getText());
        assertTrue(((JButton) Gui.field(home, "jButton1")).isVisible());
        assertTrue(((JButton) Gui.field(home, "jButton3")).isVisible());
    }

    @Test
    void customerLoginHidesAdminSections() {
        loginWith(TestDatabase.CUSTOMER_EMAIL, TestDatabase.CUSTOMER_PASSWORD);

        assertTrue(UserSession.isCustomer());
        Home_Page home = (Home_Page) Gui.openWindows("Home_Page").get(0);
        assertFalse(((JButton) Gui.field(home, "jButton1")).isVisible());
        assertFalse(((JButton) Gui.field(home, "jButton3")).isVisible());

        Gui.call(home, "jButton1ActionPerformed", (Object) null);
        Gui.call(home, "jButton3ActionPerformed", (Object) null);
        assertTrue(Gui.shown("not authorized to manage customers"));
        assertTrue(Gui.shown("not authorized to manage employees"));

        Gui.click(home, "jButton4");
        assertEquals(1, Gui.openWindows("CustomerPortal").size());
    }

    @Test
    void adminNavigatesToEveryModuleAndLogsOut() {
        AuthenticatedUser admin = new AuthenticatedUser(TestDatabase.ADMIN_ID, "ADMIN", "EMPLOYEE");
        Home_Page home = Gui.visible(Gui.create(() ->
                new Home_Page(login, admin, ApplicationFactory.createUserProfileService())));

        Gui.click(home, "jButton1");
        assertEquals(1, Gui.openWindows("Customers").size());
        Gui.click(home, "jButton3");
        assertEquals(1, Gui.openWindows("Employees").size());
        Gui.click(home, "jButton4");
        assertEquals(1, Gui.openWindows("Restaurants").size());
        Gui.click(home, "jButton5");
        assertEquals(1, Gui.openWindows("Orders").size());

        Gui.click(home, "jButton7");
        assertFalse(home.isDisplayable());
        assertTrue(login.isVisible());
    }

    @Test
    void logoutWithoutParentOpensNewLoginScreen() {
        AuthenticatedUser driver = new AuthenticatedUser(TestDatabase.BUSY_DRIVER_ID, "DRIVER", "EMPLOYEE");
        Home_Page home = Gui.visible(Gui.create(() ->
                new Home_Page(null, driver, ApplicationFactory.createUserProfileService())));

        Gui.click(home, "jButton7");

        assertEquals(2, Gui.openWindows("Start").size());
    }

    @Test
    void profileErrorShowsGenericWelcome() {
        UserProfileService profiles = mock(UserProfileService.class);
        when(profiles.getDisplayName(anyInt(), anyString())).thenThrow(new IllegalStateException("x"));
        AuthenticatedUser admin = new AuthenticatedUser(1, "ADMIN", "EMPLOYEE");

        Home_Page home = Gui.create(() -> new Home_Page(null, admin, profiles));

        assertEquals("Welcome to our Company, User", ((JLabel) Gui.field(home, "jLabel7")).getText());
    }

    @Test
    void moduleErrorsAreShownWhenDatabaseIsDown() {
        AuthenticatedUser admin = new AuthenticatedUser(1, "ADMIN", "EMPLOYEE");
        Home_Page home = Gui.visible(Gui.create(() ->
                new Home_Page(null, admin, ApplicationFactory.createUserProfileService())));
        TestDatabase.execute("DROP SCHEMA public CASCADE; CREATE SCHEMA public");

        Gui.click(home, "jButton1");
        Gui.click(home, "jButton3");
        Gui.click(home, "jButton4");
        Gui.click(home, "jButton5");

        assertTrue(Gui.messages().size() >= 3, Gui.messages().toString());
    }
}
