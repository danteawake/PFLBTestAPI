package ui.pages;

import ui.step.TableStep;
import ui.wrappers.DropDown;

public abstract class BasePage {

    public final DropDown usersBuyOrSellCarTab = new DropDown("Users", "Buy or sell car");
    public final DropDown housesCreateNewTab = new DropDown("Houses", "Create new");
    public final DropDown housesSettleOrEvictUserTab = new DropDown("Houses", "Settle or evict user");
    protected final TableStep tableStep = new TableStep();
}
