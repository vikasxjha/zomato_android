package com.zomato.automation.pages.screens;

import com.zomato.automation.pages.BasePage;
import io.qameta.allure.Step;

/**
 * Search screen — restaurant and food item search.
 */
public class SearchScreen extends BasePage {

    public SearchScreen() {
        super("search_screen");
    }

    @Step("Search for: {query}")
    public void searchFor(String query) {
        type("search_input", query);
        waitForLoaders();
    }

    @Step("Clear search input")
    public void clearSearch() {
        click("clear_search_button");
    }

    @Step("Tap first search result")
    public void tapFirstResult() {
        click("first_search_result");
        waitForLoaders();
    }

    @Step("Tap search result at index: {index}")
    public void tapResultAtIndex(int index) {
        findAll("search_result_items").get(index).click();
        waitForLoaders();
    }

    @Step("Get search result count")
    public int getSearchResultCount() {
        return getCount("search_result_items");
    }

    @Step("Check if no results message is shown")
    public boolean isNoResultsDisplayed() {
        return isDisplayed("no_results_message");
    }

    @Override
    public boolean isLoaded() {
        return isDisplayed("search_input");
    }
}
