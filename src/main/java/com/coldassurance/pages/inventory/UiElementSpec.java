package com.coldassurance.pages.inventory;

import org.openqa.selenium.By;

import java.util.Arrays;
import java.util.List;

/**
 * One UI control/region expected on a page. {@code anyOf} locators are OR'd —
 * the element passes if any locator finds a displayed node.
 */
public final class UiElementSpec {

    private final String name;
    private final List<By> anyOf;
    private final boolean required;

    private UiElementSpec(String name, boolean required, By... anyOf) {
        this.name = name;
        this.required = required;
        this.anyOf = Arrays.asList(anyOf);
    }

    public static UiElementSpec required(String name, By... anyOf) {
        return new UiElementSpec(name, true, anyOf);
    }

    public static UiElementSpec optional(String name, By... anyOf) {
        return new UiElementSpec(name, false, anyOf);
    }

    public String name() {
        return name;
    }

    public boolean required() {
        return required;
    }

    public List<By> anyOf() {
        return anyOf;
    }
}
