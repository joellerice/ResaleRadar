module org.example.psh {
    requires javafx.controls;
    requires javafx.fxml;


    opens org.example.psh to javafx.fxml;
    exports org.example.psh;
}