module org.example.psh {
    requires javafx.controls;
    requires javafx.fxml;
    requires playwright;

    opens org.example.psh to javafx.fxml;
    exports org.example.psh;
}