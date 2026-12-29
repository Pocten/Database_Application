import dto.ExaminationDto;
import dto.PacientDto;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Drives the real window through its buttons against an in-memory database. Needs a display (xvfb-run in CI). */
class ControllerTest {

    private static Controller ui;

    @BeforeAll
    static void openWindow() throws Exception {
        if (System.getenv("DB_URL") == null) {
            System.setProperty("db.url", "jdbc:h2:mem:test;DB_CLOSE_DELAY=-1");
        }
        CompletableFuture<Void> started = new CompletableFuture<>();
        Platform.startup(() -> started.complete(null));
        started.get(30, TimeUnit.SECONDS);
        fx(() -> {
            FXMLLoader loader = new FXMLLoader(ControllerTest.class.getResource("/UI.fxml"));
            loader.load();
            ui = loader.getController();
            return null;
        });
    }

    @Test
    void patientAndExaminationsFromCreationToDeletion() throws Exception {
        fx(() -> {
            assertEquals(3, ui.psychiatrist_table.getItems().size(), "an empty database gets demo psychiatrists");

            fillPatient("Zoë", "Nováková", "9001011234", "30", "Praha 6");
            ui.pacient_create_button.fire();
            assertEquals(1, ui.pacient_table.getItems().size(), "letters with accents and a district are accepted");

            // the same birth number again is refused and the field is marked
            fillPatient("Other", "Person", "9001011234", "40", "Brno");
            ui.pacient_create_button.fire();
            assertEquals(1, ui.pacient_table.getItems().size());
            assertTrue(marked(ui.pacient_rodne_cislo_filed));

            click(ui.pacient_table);
            ui.pacient_city_filed.setText("Ostrava");
            ui.pacient_update_button.fire();
            assertEquals("Ostrava", patient().getCity());

            // one patient can be examined more than once
            examination(LocalDate.now().toString(), "09:30", patient().getId(), 1);
            examination(LocalDate.now().plusDays(7).toString(), "23:59", patient().getId(), 1);
            assertEquals(2, ui.examination_table.getItems().size());

            examination(LocalDate.now().minusDays(1).toString(), "10:00", patient().getId(), 1);
            assertTrue(marked(ui.examination_date_filed), "a past date is refused");
            examination("2999-13-45", "10:00", patient().getId(), 1);
            assertTrue(marked(ui.examination_date_filed), "a date that does not exist is refused");
            examination(LocalDate.now().toString(), "24:30", patient().getId(), 1);
            assertTrue(marked(ui.examination_time_filed));
            examination(LocalDate.now().toString(), "10:00", 999999, 1);
            assertTrue(marked(ui.examination_pacient_id_filed), "an unknown patient is refused");
            assertEquals(2, ui.examination_table.getItems().size());

            ui.examination_table.getSelectionModel().select(0);
            ui.examination_delete_button.fire();
            assertEquals(1, ui.examination_table.getItems().size());
            assertEquals("23:59", ((ExaminationDto) ui.examination_table.getItems().get(0)).getTime());

            // deleting the patient takes the remaining examination with them
            ui.pacient_table.getSelectionModel().select(0);
            ui.pacient_delete_button.fire();
            assertEquals(0, ui.pacient_table.getItems().size());
            assertEquals(0, ui.examination_table.getItems().size());
            return null;
        });
    }

    private static PacientDto patient() {
        return (PacientDto) ui.pacient_table.getItems().get(0);
    }

    private static void fillPatient(String first, String last, String number, String age, String city) {
        ui.pacient_first_name_filed.setText(first);
        ui.pacient_last_name_filed.setText(last);
        ui.pacient_rodne_cislo_filed.setText(number);
        ui.pacient_age_filed.setText(age);
        ui.pacient_city_filed.setText(city);
    }

    private static void examination(String date, String time, long patient, long psychiatrist) {
        ui.examination_pacient_id_filed.setText(String.valueOf(patient));
        ui.examination_psychiatrist_id_filed.setText(String.valueOf(psychiatrist));
        ui.examination_date_filed.setText(date);
        ui.examination_time_filed.setText(time);
        ui.examination_department_filed.setText("2");
        ui.examination_room_filed.setText("12");
        ui.examinetion_create_button.fire();
    }

    private static boolean marked(TextField field) {
        return field.getStyleClass().contains(Controller.VALIDATION_ERROR_CLASS);
    }

    private static void click(javafx.scene.control.TableView<?> table) {
        table.getSelectionModel().select(0);
        table.getOnMouseClicked().handle(new MouseEvent(MouseEvent.MOUSE_CLICKED, 0, 0, 0, 0, MouseButton.PRIMARY, 1,
                false, false, false, false, true, false, false, true, false, true, null));
    }

    private static <T> T fx(java.util.concurrent.Callable<T> action) throws Exception {
        CompletableFuture<T> result = new CompletableFuture<>();
        Platform.runLater(() -> {
            try {
                result.complete(action.call());
            } catch (Throwable e) {
                result.completeExceptionally(e);
            }
        });
        return result.get(60, TimeUnit.SECONDS);
    }
}
