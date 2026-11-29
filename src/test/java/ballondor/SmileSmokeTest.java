package ballondor;

import org.junit.jupiter.api.Test;
import smile.data.DataFrame;
import smile.data.formula.Formula;
import smile.regression.LinearModel;
import smile.regression.OLS;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Confirms the Smile dependency works in this environment before the real model relies on it.
 */
class SmileSmokeTest {

    @Test
    void linearRegressionFitsAndPredictsASimpleLine() {
        // y = 2x + 1
        double[][] table = {{1, 3}, {2, 5}, {3, 7}, {4, 9}};
        LinearModel model = OLS.fit(Formula.lhs("y"), DataFrame.of(table, "x", "y"));

        // Smile 3.1.x may require the response column when predicting, so a dummy 0 is supplied.
        DataFrame query = DataFrame.of(new double[][] {{5, 0}}, "x", "y");

        assertEquals(11.0, model.predict(query)[0], 1e-6);
    }
}