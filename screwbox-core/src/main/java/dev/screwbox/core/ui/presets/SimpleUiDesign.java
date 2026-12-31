package dev.screwbox.core.ui.presets;

import dev.screwbox.core.graphics.Canvas;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.options.TextDrawOptions;
import dev.screwbox.core.ui.UiDesign;

import static dev.screwbox.core.assets.FontBundle.NEONSTRIKE;
import static dev.screwbox.core.graphics.Color.GREY;
import static dev.screwbox.core.graphics.Color.WHITE;
import static dev.screwbox.core.graphics.Color.YELLOW;
import static dev.screwbox.core.graphics.options.TextDrawOptions.font;

public class SimpleUiDesign implements UiDesign {

    private static final TextDrawOptions SELECTABLE = font(NEONSTRIKE)
        .scale(2)
        .alignCenter()
        .styleFont(1, NEONSTRIKE.colorAsset(GREY));

    private static final TextDrawOptions SELECTED = font(NEONSTRIKE.colorAsset(YELLOW))
        .scale(2.5)
        .alignCenter()
        .styleFont(1, NEONSTRIKE.colorAsset(Color.hex("#fff77a")));

    private static final TextDrawOptions INACTIVE = font(NEONSTRIKE.colorAsset(WHITE.opacity(0.2)))
        .scale(2)
        .alignCenter()
        .styleFont(1, NEONSTRIKE.colorAsset(GREY));

    @Override
    public void renderSelectableItem(final String label, final Canvas canvas) {
        canvas.drawText(canvas.size().center(), label, SELECTABLE);
    }

    @Override
    public void renderSelectedItem(final String label, final Canvas canvas) {
        canvas.drawText(canvas.size().center(), label, SELECTED);
    }

    @Override
    public void renderInactiveItem(String label, Canvas canvas) {
        canvas.drawText(canvas.size().center(), label, INACTIVE);
    }

}
