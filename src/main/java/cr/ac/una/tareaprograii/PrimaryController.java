package cr.ac.una.tareaprograii;
/***********************************************************
*                                                          *
*                      GENERALES otro                          *
*                                                          *
************************************************************/
import java.io.IOException;
import javafx.fxml.FXML;

public class PrimaryController {

    @FXML
    private void switchToSecondary() throws IOException {
        App.setRoot("secondary");
    }
}
