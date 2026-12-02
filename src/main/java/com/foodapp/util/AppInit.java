package com.foodapp.util;

import com.foodapp.dao.UserDAO;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.mindrot.jbcrypt.BCrypt;

/** On start-up, creates the administrator account from db.properties if it does not exist. */
@WebListener
public class AppInit implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent e) {
        try {
            String email = DBUtil.prop("admin.email");
            String pass = DBUtil.prop("admin.password");
            UserDAO dao = new UserDAO();
            if (dao.findByEmail(email) == null) {
                dao.create("Administrator", email, "", BCrypt.hashpw(pass, BCrypt.gensalt()), "ADMIN");
                System.out.println("[food] Admin account created: " + email);
            }
        } catch (Exception ex) {
            System.err.println("[food] Could not create admin account. Is MySQL running and schema.sql imported?");
            ex.printStackTrace();
        }
    }
}
