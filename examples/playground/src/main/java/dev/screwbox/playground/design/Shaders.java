package dev.screwbox.playground.design;

import dev.screwbox.core.Ease;
import dev.screwbox.core.assets.Asset;
import dev.screwbox.core.assets.AssetBundle;
import dev.screwbox.core.graphics.Color;
import dev.screwbox.core.graphics.ShaderSetup;
import dev.screwbox.core.graphics.shader.ColorizeShader;

import static dev.screwbox.core.Duration.ofMillis;
import static dev.screwbox.core.graphics.ShaderSetup.shader;

public enum Shaders implements AssetBundle<ShaderSetup> {

    HURT(shader(new ColorizeShader(Color.WHITE)).ease(Ease.SINE_IN_OUT).duration(ofMillis(250)));

    private final Asset<ShaderSetup> options;

    Shaders(final ShaderSetup options) {
        this.options = Asset.asset(() -> options);
    }

    @Override
    public Asset<ShaderSetup> asset() {
        return options;
    }
}
