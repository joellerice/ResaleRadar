package org.example.psh;

import javafx.concurrent.Task;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;

public class MainController {

    @FXML
    private Button runButton;

    @FXML
    private Label warning;

    @FXML
    private ImageView logo;

    @FXML
    private TextField enterText;

    @FXML
    private ScatterChart<Number,Number> graph;

    @FXML
    private CheckBox toggleGraph;

    @FXML
    private ComboBox<String> conditionBox;

    @FXML
    private void initialize() {
        logo.setVisible(true);
        warning.setVisible(false);
        runButton.setStyle("-fx-background-color: #f5baba");
        graph.setVisible(false);
        conditionBox.getItems().addAll("New", "Used");
    }

    @FXML
    private void startButton(){
        intro.setVisible(false);
        start.setVisible(false);
        question.setVisible(false);


        enterText.setVisible(true);
        toggleGraph.setVisible(true);
        sellPrompt.setVisible(true);
        runButton.setVisible(true);
        conditionBox.setVisible(true);
        recLabel.setVisible(true);
        dynamicLabel.setVisible(true);
    }


    @FXML
    private ProgressIndicator progress;


    @FXML
    private Rectangle boxL;
    @FXML Rectangle boxR;


    @FXML
    private TextArea intro;
    @FXML
    private Label sellPrompt;
    @FXML
    private Button start;
    @FXML
    private Label loading;
    @FXML
    private Label recLabel;
    @FXML
    private Label question;


    @FXML
    private Label dynamicLabel;

    public void setPrice(String p){
        dynamicLabel.setText(p);
    }


    @FXML
    private void onRunButtonClick(){
        System.out.println("run button clicked");

        String itemName = enterText.getText().trim();
        String condition = conditionBox.getValue();

        if (itemName.isEmpty() || condition == null) {
            warning.setVisible(true);
            warning.setText("Please fill all fields");
            return;
        }
        else{
            loading.setVisible(true);
        }
        warning.setText("Loaded!");
        boolean isUsed = condition.equals("Used");

        // call backend scraper
        PoshmarkScraper scraper = new PoshmarkScraper();
        ArrayList<Card> cards = scraper.navigateToPage(itemName, isUsed);
        int recommendedPrice = scraper.getRecommendedPrice();
        dynamicLabel.setText("$" + recommendedPrice);

        // graph points
        for (Card c : cards) {
            addPoint(c.getOriginalPrice(), c.getSoldPrice());
        }
        loading.setVisible(false);
        warning.setVisible(true);
        warning.setText("Done!");
    }

    @FXML
    private void onTextEntered(){
        String input = enterText.getText();
        System.out.println("text entered: " + input);
    }

    @FXML
    private void changeColorHover(){
        // color must be 6 hex digits
        runButton.setStyle("-fx-background-color: #ec1717");
    }

    @FXML
    private void changeColorNormal(){
        runButton.setStyle("-fx-background-color: #f5baba");
    }

    public void addPoint(double x, double y){
        XYChart.Series<Number, Number> series;
        if (graph.getData().isEmpty()) {
            series = new XYChart.Series<>();
            graph.getData().add(series);
        } else {
            series = graph.getData().get(0);
        }
        series.getData().add(new XYChart.Data<>(x, y));
    }

    @FXML
    private void onToggleGraph(){
        graph.setVisible(toggleGraph.isSelected());
    }
}
