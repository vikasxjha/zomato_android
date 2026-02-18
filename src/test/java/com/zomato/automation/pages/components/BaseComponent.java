package com.zomato.automation.pages.components;

import com.zomato.automation.pages.BasePage;

/**
 * Base class for reusable UI components.
 * Components represent smaller, reusable UI blocks that appear across screens
 * (e.g., restaurant cards, cart items, rating widgets).
 */
public abstract class BaseComponent extends BasePage {

    protected BaseComponent(String screenName) {
        super(screenName);
    }
}
