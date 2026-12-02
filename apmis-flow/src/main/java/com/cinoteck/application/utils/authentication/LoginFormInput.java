package com.cinoteck.application.utils.authentication;

import com.cinoteck.application.views.admin.LoginHelper;
import com.nimbusds.jose.shaded.ow2asm.Label;
import com.vaadin.flow.component.Text;
import com.vaadin.flow.component.UI;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.dependency.CssImport;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.icon.Icon;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.notification.Notification;
import com.vaadin.flow.component.notification.Notification.Position;
import com.vaadin.flow.component.notification.NotificationVariant;
import com.vaadin.flow.component.orderedlayout.FlexComponent.Alignment;
import com.vaadin.flow.component.orderedlayout.FlexComponent.JustifyContentMode;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.page.Page;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.PasswordField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.router.NavigationEvent;

import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;

public class LoginFormInput extends VerticalLayout {

	/**
	 * 
	 */
	private static final long serialVersionUID = 5414191151831756239L;
	private TextField username;
	private PasswordField password;
	private Button loginButton;
	private Icon signInIcon;
	private Anchor resetPassword;
	
	 private AccessControl accessControl;

	public LoginFormInput() {
		
		 accessControl = AccessControlFactory.getInstance().createAccessControl();
		  
		  
		setAlignItems(Alignment.CENTER);
		setJustifyContentMode(JustifyContentMode.CENTER);

		// Create the UI components
		username = new TextField();
		username.setPlaceholder(I18nProperties.getCaption(Captions.User_userName));
		username.setClassName("loginUsername");
		username.setId("loginUsername");
		username.setLabel(I18nProperties.getCaption(Captions.User_userName));
		username.getStyle().set("width", "100%");
		username.getStyle().set("font-weight", "200");
		username.getStyle().set("margin-bottom", "1.5em");

		password = new PasswordField();
		password.setRevealButtonVisible(false);
		password.setClassName("loginUsername");
		password.setLabel(I18nProperties.getCaption(Captions.Login_password));
		password.getStyle().set("width", "100%");
		password.setPlaceholder(I18nProperties.getCaption(Captions.Login_password));
		password.getStyle().set("font-weight", "200");
		password.getStyle().set("margin-bottom", "1.5em");

		signInIcon = new Icon(VaadinIcon.SIGN_OUT_ALT);
		signInIcon.getStyle().set("color", "#0D6938 !important");
		signInIcon.setId("signInIcon");

		loginButton = new Button(I18nProperties.getCaption(Captions.signIn), signInIcon);
		loginButton.getStyle().set("width", "100%");
		loginButton.getStyle().set("margin-top", "20px");
		loginButton.setClassName("loginButton");
		loginButton.getStyle().set("background", "white");
		loginButton.getStyle().set("color", "green");
		loginButton.getStyle().set("margin-bottom", "1em");
		
//		Icon loginIcon  = new Icon(VaadinIcon.SIGN_IN);
//		loginIcon.getStyle().set("color", "#0D6938 !important");
//		loginButton.setIcon(loginIcon);

		// Setting the login button action
		loginButton.addClickListener(event -> {
			String usernameValue = username.getValue();
			String passwordValue = password.getValue();
			if(usernameValue != null || username.getValue().isEmpty()) {
				
			
		//	if (isValidCredentials(usernameValue, passwordValue)) {
			System.out.println("___________________________________step 1");
				if (accessControl.signIn(usernameValue, passwordValue)) {
//					
//		        Notification.show("Login successful!");
//
//		        loginButton.getUI().ifPresent(ui -> {
//		            Page page = ui.getPage();
//		            page.setLocation("dashboard");
//		        });
					
					Notification.show("YEAHHHH");
		    } else {
				Notification notification = new Notification();
				notification.setPosition(Position.MIDDLE);
				notification.addThemeVariants(NotificationVariant.LUMO_ERROR);
				Div text = new Div(new Text(I18nProperties.getCaption(Captions.loginFailedPleaseCheckYourUsernameAndPasswordAndTryAgain)));

				Button closeButton = new Button(new Icon("lumo", "cross"));
				closeButton.addThemeVariants(ButtonVariant.LUMO_TERTIARY_INLINE);
				closeButton.getElement().setAttribute("aria-label", "Close");
				closeButton.addClickListener(e -> {
					notification.close();
				});

				HorizontalLayout layout = new HorizontalLayout(text, closeButton);
				layout.setAlignItems(Alignment.CENTER);

				notification.add(layout);
				notification.open();
			}
			}else {
			System.out.println("___________________________________username empty");
			}
		});
	
		
		resetPassword = new Anchor("#", "Reset Password");
		resetPassword.getStyle().set("color", "white");
		
		
		VerticalLayout fieldsLayout = new VerticalLayout(username, password, loginButton);
		fieldsLayout.setAlignItems(Alignment.CENTER);
		add(fieldsLayout);

	}

	private boolean isValidCredentials(String username, String password) {
		// Add your authentication logic here
		return username.equals("admin@example.com") && password.equals("admin");
	}

}
