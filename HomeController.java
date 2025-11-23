package com.example.system.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import com.example.system.dtos.LoginResponse;
import com.example.system.models.StudentBalance;
import com.example.system.models.User;
import com.example.system.repositories.UserRepository;
import com.example.system.session.SessionManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.stage.Stage;
import javafx.stage.Window;

@Component
public class HomeController {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label tuitionAmountLabel;

    @Autowired
    private SessionManager sessionManager;
    
    @Autowired
    private ApplicationContext springContext;

    @Autowired
    private UserRepository userRepository;

    @FXML
    public void initialize() {
        System.out.println("HomeController loaded.");
        loadUserData();
    }

    private void loadUserData() {
        LoginResponse currentUser = sessionManager.getCurrentUser();
        
        if (currentUser != null) {
            System.out.println("Current user: " + currentUser.getUsername() + " - " + currentUser.getFullName());
            
            // Update the welcome label
            if (welcomeLabel != null) {
                welcomeLabel.setText("Welcome, " + currentUser.getFullName());
                System.out.println("Updated welcomeLabel");
            }

            // Load balance data from database
            User user = userRepository.findByUsername(currentUser.getUsername()).orElse(null);
            if (user != null) {
                System.out.println("Found user in database: " + user.getFullName());
                
                StudentBalance balance = user.getStudentBalance();
                if (balance != null) {
                    System.out.println("Student balance found: ₱" + balance.getRemainingBalance());
                    
                    if (tuitionAmountLabel != null) {
                        String balanceText = "₱" + String.format("%,.2f", balance.getRemainingBalance());
                        tuitionAmountLabel.setText(balanceText);
                        System.out.println("Updated tuitionAmountLabel to: " + balanceText);
                    }
                } else {
                    System.out.println("No student balance found for user");
                    if (tuitionAmountLabel != null) {
                        tuitionAmountLabel.setText("₱0.00");
                    }
                }
            }
        } else {
            System.out.println("No user found in session");
        }
    }

    @FXML
    public void handleLogout(ActionEvent event) {
        sessionManager.clearSession();
        System.out.println("User logged out");
        navigateToLogin(event);
    }

    @FXML
    public void handleTuitionBalance(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/TuitionBalance.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            Stage stage = getStageFromEvent(event);
            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.setTitle("Tuition Balance");
                stage.show();
                System.out.println("Loaded tuition balance page");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to load Tuition Balance page: " + e.getMessage());
        }
    }

    private void navigateToLogin(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            loader.setControllerFactory(springContext::getBean);
            Parent root = loader.load();

            Stage stage = getStageFromEvent(event);
            if (stage != null) {
                stage.setScene(new Scene(root));
                stage.setTitle("Login - PaySTI");
                stage.show();
                System.out.println("Loaded login page");
            }
        } catch (Exception e) {
            e.printStackTrace();
            showError("Failed to load Login page: " + e.getMessage());
        }
    }

    private Stage getStageFromEvent(ActionEvent event) {
        if (event == null) {
            for (Window window : Window.getWindows()) {
                if (window instanceof Stage && window.isShowing()) {
                    return (Stage) window;
                }
            }
            return null;
        }
        
        Object source = event.getSource();
        try {
            if (source instanceof MenuItem) {
                MenuItem item = (MenuItem) source;
                return (Stage) item.getParentPopup().getOwnerWindow();
            } else {
                return (Stage) ((javafx.scene.Node) source).getScene().getWindow();
            }
        } catch (Exception e) {
            for (Window w : Window.getWindows()) {
                if (w instanceof Stage && w.isShowing()) {
                    return (Stage) w;
                }
            }
            return null;
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR, message);
        alert.setHeaderText(null);
        alert.show();
    }
}