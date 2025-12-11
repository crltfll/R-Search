module ph.edu.dlsu.rsearch_v3 {
    requires javafx.controls;
    requires javafx.fxml;
    requires jbcrypt;
    requires org.apache.commons.csv;
    requires java.desktop;
    requires java.sql;
    requires javafx.swing;
    requires org.apache.pdfbox;

    exports ph.edu.dlsu.rsearch_v3;

    opens ph.edu.dlsu.rsearch_v3 to javafx.fxml;
//    opens ph.edu.dlsu.rsearch_v3 to javafx.base;


}