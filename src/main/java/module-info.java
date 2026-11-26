module com.workflow.spaceshooter {
    requires javafx.controls;
    requires javafx.fxml;


    opens com.workflow.spaceshooter to javafx.fxml;
    exports com.workflow.spaceshooter;
}