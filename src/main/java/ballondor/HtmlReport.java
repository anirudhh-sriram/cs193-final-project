package ballondor;

import java.util.ArrayList;

/**
 * Builds an HTML page with a season dropdown and, for each season, the predicted top 30
 * with the factors that affected each probability.
 * The file opens straight in a browser.
 */
public class HtmlReport {

    private static final String HEAD = """
            <!DOCTYPE html>
            <html>
            <head>
            <meta charset="utf-8">
            <title>Ballon d'Or Predictor</title>
            <style>
              body { font-family: sans-serif; max-width: 820px; margin: 2em auto; }
              table { border-collapse: collapse; width: 100%; }
              th, td { text-align: left; padding: 4px 8px; border-bottom: 1px solid #ddd; }
              summary { cursor: pointer; }
            </style>
            </head>
            <body>
            <h1>Ballon d'Or Predictor</h1>
            """;

    private static final String SCRIPT = """
            <script>
              // Show only the section for the chosen season.
              function show(year) {
                for (const section of document.querySelectorAll('section')) {
                  section.hidden = section.id !== 'y' + year;
                }
              }
              show(document.getElementById('season').value);
            </script>
            </body>
            </html>
            """;

    public static String build(ArrayList<SeasonResult> results) {
        StringBuilder html = new StringBuilder(HEAD);

        html.append("<label>Season: <select id=\"season\" onchange=\"show(this.value)\">\n");
        for (SeasonResult result : results) {
            html.append("<option value=\"").append(result.season()).append("\">")
                    .append(result.seasonLabel()).append("</option>\n");
        }
        html.append("</select></label>\n");

        for (SeasonResult result : results) {
            html.append(sectionFor(result));
        }
        html.append(SCRIPT);
        return html.toString();
    }

    private static String sectionFor(SeasonResult result) {
        StringBuilder section = new StringBuilder();
        section.append("<section id=\"y").append(result.season()).append("\">\n");
        section.append("<p>The model was trained on all the other seasons, so it has never seen this one.</p>\n");
        section.append("<p>").append(escape(ConsoleReport.summarize(result.score()))).append("</p>\n");
        section.append("<table><tr><th>#</th><th>Player (click for why)</th><th>Club</th>"
                + "<th>Win prob.</th><th>Real rank</th></tr>\n");

        for (ExplainedPrediction nominee : result.nominees()) {
            Prediction prediction = nominee.prediction();
            PlayerSeason player = prediction.row().player();
            section.append("<tr><td>").append(prediction.predictedRank()).append("</td>");
            section.append("<td><details><summary>").append(escape(player.stats().player())).append("</summary>");
            section.append(factorList(nominee)).append("</details></td>");
            section.append("<td>").append(escape(player.stats().squad())).append("</td>");
            section.append(String.format("<td>%.1f%%</td>", prediction.winProbability() * 100));
            section.append("<td>").append(player.rankLabel()).append("</td></tr>\n");
        }
        section.append("</table>\n</section>\n");
        return section.toString();
    }

    private static String factorList(ExplainedPrediction nominee) {
        StringBuilder list = new StringBuilder("<ul>");
        for (Factor factor : nominee.factors()) {
            list.append(String.format("<li>%s: %+.2f pts</li>", escape(factor.name()), factor.contribution() * 100));
        }
        return list.append("</ul>").toString();
    }

    // Names come from data files, so special characters are escaped instead of being trusted as HTML.
    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}