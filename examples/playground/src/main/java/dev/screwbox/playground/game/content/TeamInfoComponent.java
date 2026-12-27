package dev.screwbox.playground.game.content;

import dev.screwbox.core.environment.Component;
import dev.screwbox.core.environment.Entity;
import dev.screwbox.core.graphics.Color;

import java.util.ArrayList;
import java.util.List;

public class TeamInfoComponent implements Component {

    public Color color;
    public String name;
    public int index;
    public int score;
    public List<Entity> deadPlayers = new ArrayList<>();
}
