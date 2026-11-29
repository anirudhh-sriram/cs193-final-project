package ballondor;

import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.regression.LinearModel;
import smile.regression.OLS;

import java.util.ArrayList;

/**
 * Linear model that predicts the share of a season's Ballon D'Or points a player receives.
 */
public class VoteShareModel {

    private static final String TARGET_NAME = "vote_share";

    private final LinearModel model;

    private VoteShareModel(LinearModel model) {
        this.model = model;
    }

    public static VoteShareModel train(ArrayList<FeatureRow> allRows, int[] trainingSeasons) {
        ArrayList<FeatureRow> trainingRows = new ArrayList<>();
        //loop ensures that the model only learns from the designated training seasons, and not from
        //validation or test seasons.
        for (FeatureRow row : allRows) {
            if (containsSeason(trainingSeasons, seasonOf(row))) {
                trainingRows.add(row);
            }
        }
        if (trainingRows.isEmpty()) {
            throw new IllegalArgumentException("No rows found for the training seasons");
        }

        DataFrame frame = toDataFrame(trainingRows, voteShares(trainingRows));
        // Formula.lhs("vote_share") means that vote_share is the column that is the answer, and all
        // the other columns are inputs.
        return new VoteShareModel(OLS.fit(Formula.lhs(TARGET_NAME), frame));
    }

    public double[] score(ArrayList<FeatureRow> rows) {
        // 0s are passed into the answer column because the real answers aren't known or hidden.
        DataFrame frame = toDataFrame(rows, new double[rows.size()]);
        return model.predict(frame);
    }

    public double weightOf(String featureName) {
        return model.coefficients()[FeatureBuilder.indexOf(featureName)];
    }

    public double intercept() {
        return model.intercept();
    }

    /**
     * Each nominee's points divided by the total points in their season and everyone else gets 0.
     */
    public static double[] voteShares(ArrayList<FeatureRow> rows) {
        double[] shares = new double[rows.size()];
        for (int i = 0; i < rows.size(); i++) {
            PlayerSeason player = rows.get(i).player();
            if (player.isNominee()) {
                shares[i] = player.points() / (double) totalPointsInSeason(rows, seasonOf(rows.get(i)));
            }
        }
        return shares;
    }

    // Only nominees call this (about 240 rows), so scanning all rows each time is fast enough.
    private static int totalPointsInSeason(ArrayList<FeatureRow> rows, int season) {
        int total = 0;
        for (FeatureRow row : rows) {
            if (seasonOf(row) == season) {
                total += row.player().points();
            }
        }
        return total;
    }

    private static DataFrame toDataFrame(ArrayList<FeatureRow> rows, double[] targets) {
        int featureCount = FeatureBuilder.FEATURE_NAMES.length;
        double[][] table = new double[rows.size()][featureCount + 1];
        for (int i = 0; i < rows.size(); i++) {
            //copies array from rows.get(i) into table[i], to copy the feature values.
            System.arraycopy(rows.get(i).features(), 0, table[i], 0, featureCount);
            table[i][featureCount] = targets[i];
        }

        String[] columnNames = new String[featureCount + 1];
        //copies array from FEATURE_NAMES into columnNames, to copy column headers.
        System.arraycopy(FeatureBuilder.FEATURE_NAMES, 0, columnNames, 0, featureCount);
        columnNames[featureCount] = TARGET_NAME;
        return DataFrame.of(table, columnNames);
    }

    private static int seasonOf(FeatureRow row) {
        return row.player().stats().seasonEndYear();
    }

    private static boolean containsSeason(int[] seasons, int season) {
        for (int candidate : seasons) {
            if (candidate == season) {
                return true;
            }
        }
        return false;
    }
}