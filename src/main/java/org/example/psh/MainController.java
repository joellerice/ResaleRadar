package org.example.psh;

import javafx.concurrent.Task;
import java.util.ArrayList;
import javafx.fxml.FXML;
import javafx.scene.chart.ScatterChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;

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
    private CheckBox watchScraping;

    @FXML
    private ComboBox<String> conditionBox;

    @FXML
    private void initialize() {
        graph.getXAxis().setLabel("Selling Price ($)");
        graph.getYAxis().setLabel("Price Score");
        graph.setTitle("Higher Score = Better Recommended Price");
        toggleGraph.setDisable(true);

        logo.setVisible(true);
        warning.setVisible(false);
        loading.setVisible(false);
        progress.setVisible(false);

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
        watchScraping.setVisible(true);
        sellPrompt.setVisible(true);
        runButton.setVisible(true);
        conditionBox.setVisible(true);
        recLabel.setVisible(true);
        dynamicLabel.setVisible(true);
    }

    @FXML
    private ProgressIndicator progress;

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

        loading.setVisible(true);
        progress.setVisible(true);
        runButton.setDisable(true);
        watchScraping.setDisable(true);
        toggleGraph.setDisable(true);
        toggleGraph.setSelected(false);
        graph.setVisible(false);
        warning.setVisible(false);
        graph.getData().clear();

        boolean isUsed = condition.equals("Used");
        boolean showBrowser = watchScraping.isSelected();

        // scrape in the background so the interface remains responsive
        Task<ArrayList<Card>> task = new Task<>() {
            @Override
            protected ArrayList<Card> call() {
                PoshmarkScraper scraper = new PoshmarkScraper();
                ArrayList<Card> cards = scraper.navigateToPage(itemName, isUsed, showBrowser);
                return cards;            }
        };

        task.setOnSucceeded(event -> {
            ArrayList<Card> cards = task.getValue();
            System.out.println("Listings after IQR: " + Card.removeOutliers(cards).size());

            int recommendedPrice = Card.calculatePrice(cards);
            dynamicLabel.setText(recommendedPrice > 0 ?
                    "$" + recommendedPrice : "No results");
            graph.getData().clear();

            // remove outliers before plotting the prices
            ArrayList<Integer> prices = new ArrayList<>();

            for (Card c : Card.removeOutliers(cards)) {
                prices.add(c.getSoldPrice());
            }

            prices = Card.mergeSort(prices);

            // plot each possible price against its score
            for(int i = 0; i < prices.size(); i++)
            {
                if(i > 0 && prices.get(i).equals(prices.get(i - 1)))
                {
                    continue;
                }

                int price = prices.get(i);
                double score = price * ((double)(prices.size() - i) / prices.size());

                addPoint(price, score);
            }

            loading.setVisible(false);
            progress.setVisible(false);
            runButton.setDisable(false);
            watchScraping.setDisable(false);
            toggleGraph.setDisable(prices.isEmpty());
            warning.setVisible(true);
            warning.setText("Done!");
        });

        task.setOnFailed(event -> {
            loading.setVisible(false);
            progress.setVisible(false);
            runButton.setDisable(false);
            watchScraping.setDisable(false);
            warning.setVisible(true);
            warning.setText("Scraping failed.");
            task.getException().printStackTrace();
        });

        new Thread(task).start();
    }

    @FXML
    private void onTextEntered(){
        String input = enterText.getText();
        System.out.println("text entered: " + input);
    }

    @FXML
    private void changeColorHover(){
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