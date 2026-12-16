package com.university.client.ui;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

/** Colors and styles for all screens. */
public final class Theme {

    private static final String CSS = """
        .root { -fx-font-family: "Segoe UI"; -fx-font-size: 14px; -fx-background-color: #eef3f8; }
        .button { -fx-background-color: #0f766e; -fx-text-fill: white; -fx-background-radius: 8;
                  -fx-padding: 9 18; -fx-cursor: hand; -fx-font-weight: bold; }
        .button:hover { -fx-background-color: #115e59; }
        .button:focused { -fx-border-color: #f59e0b; -fx-border-width: 2; -fx-border-radius: 8; }
        .text-field, .combo-box { -fx-background-color: white; -fx-background-radius: 8;
                  -fx-border-color: #c5d2e0; -fx-border-radius: 8; -fx-padding: 6; }
        .text-field:focused { -fx-border-color: #0f766e; }
        .table-view { -fx-background-color: white; -fx-border-color: #c5d2e0; }
        .table-view .column-header, .table-view .filler { -fx-background-color: #1e3a5f; }
        .table-view .column-header .label { -fx-text-fill: white; -fx-padding: 6; }
        .table-row-cell { -fx-cell-size: 36px; }
        .table-row-cell:selected { -fx-background-color: #0f766e; }
        .sidebar { -fx-background-color: #1e3a5f; }
        .sidebar .button { -fx-background-color: transparent; -fx-alignment: center-left; }
        .sidebar .button:hover { -fx-background-color: #33557f; }
        .login { -fx-background-color: linear-gradient(to bottom right, #1e3a5f, #0f766e); }
        .login > .label { -fx-text-fill: white; }
        .login .button { -fx-background-color: #f59e0b; -fx-text-fill: #1f2937; -fx-pref-width: 250; }
        """;

    public static String stylesheet() {
        return "data:text/css;base64,"
                + Base64.getEncoder().encodeToString(CSS.getBytes(StandardCharsets.UTF_8));
    }
}
