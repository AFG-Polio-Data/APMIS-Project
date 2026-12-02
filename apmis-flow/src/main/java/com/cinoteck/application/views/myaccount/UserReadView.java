package com.cinoteck.application.views.myaccount;

//import com.cinoteck.application.views.admin.AdminView;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.router.Route;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.formlayout.FormLayout;
import com.vaadin.flow.component.formlayout.FormLayout.ResponsiveStep;
import com.vaadin.flow.component.html.Anchor;
import com.vaadin.flow.component.html.H2;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.tabs.Tab;
import com.vaadin.flow.component.tabs.Tabs;
import com.vaadin.flow.component.textfield.EmailField;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.dom.ElementFactory;
import de.symeda.sormas.api.i18n.Captions;
import de.symeda.sormas.api.i18n.I18nProperties;

@Route(layout = MyAccountView.class)

public class UserReadView extends VerticalLayout {

	public UserReadView() {

    

       Div userentry = new Div();
       userentry.setClassName("subtabBackground");


        Div personalInfoo = new Div();
        Paragraph infoo =new Paragraph(I18nProperties.getCaption(Captions.personalInformation));

        TextField firstnamee  = new TextField("");
        firstnamee.setLabel(I18nProperties.getCaption(Captions.firstName));

        TextField lastnamee  = new TextField("");
        lastnamee.setLabel(I18nProperties.getCaption(Captions.lastName));


        EmailField emailAddresss  = new EmailField();
        emailAddresss.setLabel(I18nProperties.getCaption(Captions.emailAddress));

        TextField phoneNumberr = new TextField();
        phoneNumberr.setLabel(I18nProperties.getCaption(Captions.phoneNumber));


        Select<String> positionn = new Select<>();
        positionn.setLabel(I18nProperties.getCaption(Captions.Person_healthcare_occupationDetails));
        positionn.setItems("Most recent first", "Rating: high to low",
                "Rating: low to high", "Price: high to low",
                "Price: low to high");
        positionn.setValue("");


        TextField addresss = new TextField();
        addresss.setLabel(I18nProperties.getCaption(Captions.address));



        FormLayout dataVieww = new FormLayout();
        dataVieww.add( firstnamee,lastnamee, emailAddresss, phoneNumberr, positionn, addresss);





        Div fieldInfoo = new Div();
        Paragraph infodataa =new Paragraph(I18nProperties.getCaption(Captions.fieldInformation));



        Select<String> provincee = new Select<>();
        provincee.setLabel(I18nProperties.getCaption(Captions.region));
        provincee.setItems("Most recent first", "Rating: high to low",
                "Rating: low to high", "Price: high to low",
                "Price: low to high");
        provincee.setValue("");



        Select<String> regionn = new Select<>();
        regionn.setLabel(I18nProperties.getCaption(Captions.area));
        regionn.setItems("Most recent first", "Rating: high to low",
                "Rating: low to high", "Price: high to low",
                "Price: low to high");
        regionn.setValue("");




        Select<String> districtt = new Select<>();
        districtt.setLabel(I18nProperties.getCaption(Captions.district));
        districtt.setItems("Most recent first", "Rating: high to low",
                "Rating: low to high", "Price: high to low",
                "Price: low to high");
        districtt.setValue("");

        TextField clusterr = new TextField();
        clusterr.setLabel(I18nProperties.getCaption(Captions.community));


        TextField streett = new TextField();
        streett.setLabel(I18nProperties.getCaption(Captions.Facility_street));


        TextField houseNumm = new TextField();
        houseNumm.setLabel(I18nProperties.getCaption(Captions.Facility_houseNumber));


        TextField addInfoo = new TextField();
        addInfoo.setLabel(I18nProperties.getCaption(Captions.Facility_additionalInformation));


        TextField postalCodee = new TextField();
        postalCodee.setLabel(I18nProperties.getCaption(Captions.Facility_postalCode));




        TextField cityy = new TextField();
        cityy.setLabel(I18nProperties.getCaption(Captions.city));


        Select<String> areaTypee = new Select<>();
        areaTypee.setLabel(I18nProperties.getCaption(Captions.Facility_areaType));
        areaTypee.setItems("Most recent first", "Rating: high to low",
                "Rating: low to high", "Price: high to low",
                "Price: low to high");
        areaTypee.setValue("");


        TextField contacPersonn = new TextField();
        contacPersonn.setLabel(I18nProperties.getCaption(Captions.Location_details));

        TextField gpslatt = new TextField();
        gpslatt.setLabel(I18nProperties.getCaption(Captions.Location_longitude));






        TextField gpslongg = new TextField();
        gpslongg.setLabel(I18nProperties.getCaption(Captions.Location_longitude));




        TextField gpsaccuracyy = new TextField();
        gpsaccuracyy.setLabel(I18nProperties.getCaption(Captions.Location_latLonAccuracy));




        FormLayout gpsdataVieww = new FormLayout();
        gpsdataVieww.setResponsiveSteps(
       	        // Use one column by default
       	        new ResponsiveStep("0", 1),
       	        // Use two columns, if the layout's width exceeds 320px
       	        new ResponsiveStep("320px", 2),
       	        // Use three columns, if the layout's width exceeds 500px
       	        new ResponsiveStep("500px", 3));
        gpsdataVieww.add( gpslatt,gpslongg,gpsaccuracyy);



        FormLayout fielddataVieww = new FormLayout();
        fielddataVieww.setResponsiveSteps(
       	        // Use one column by default
       	        new ResponsiveStep("0", 1),
       	        // Use two columns, if the layout's width exceeds 320px
       	        new ResponsiveStep("320px", 2),
       	        // Use three columns, if the layout's width exceeds 500px
       	        new ResponsiveStep("500px", 3));
        fielddataVieww.add( provincee,regionn, districtt, clusterr, streett, houseNumm, addInfoo, postalCodee, cityy, areaTypee, contacPersonn,gpsdataVieww );

        Paragraph security =new Paragraph(I18nProperties.getCaption(Captions.passwordSecurity));



        Div pwdSecc = new Div();
        pwdSecc.setClassName("superDiv");


        Div lang = new Div();
        lang.setClassName("langDiv");
        Select<String> language = new Select<>();
        language.setLabel(I18nProperties.getCaption(Captions.User_language));
        language.setItems("Most recent first", "Rating: high to low",
                "Rating: low to high", "Price: high to low",
                "Price: low to high");
        language.setValue("");

        lang.add(language);
        Div anch = new Div();
        anch.setClassName("anchDiv");
        Anchor changePwd = new Anchor();
        changePwd.setText(I18nProperties.getCaption(Captions.changePassword));
        anch.add(changePwd);




        pwdSecc.add(lang, anch);

        Div actionss = new Div();

        Button discard = new Button(I18nProperties.getCaption(Captions.actionDiscard));
        Button savee = new Button(I18nProperties.getCaption(Captions.actionSave));

        actionss.add(discard,savee );
        add(userentry,infoo,  dataVieww, infodataa, fieldInfoo, fielddataVieww ,security, pwdSecc, actionss) ;
	}
}