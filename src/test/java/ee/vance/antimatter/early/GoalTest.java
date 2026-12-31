package ee.vance.antimatter.early;

import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class GoalTest {
    @Test
    void theThreeButtonsAreAsWideAsTheRowsBelow() {
        assertEquals(310, Goal.ALL.stream().mapToInt(Goal::width).sum() + 2 * Goal.BETWEEN);
        for (int i = 0; i < 3; i++) assertEquals(i * (Goal.WIDTH + Goal.BETWEEN), i * 160 + Goal.shift(Goal.ALL.get(i)));
        assertEquals(List.of("High FPS", "Best Graphics", "Custom"), Goal.ALL.stream().map(Goal::name).toList());
        assertEquals("Your own settings.", Goal.help(Goal.CUSTOM));
    }

    @Test
    void searchFindsIt() {
        for (String s : new String[]{"fps", "graphics", "quality", "vsync", "best", "refresh rate", "custom", "defaults for this device"}) assertTrue(Goal.matches(s), s);
        assertFalse(Goal.matches(""));
        assertFalse(Goal.matches("leaves"));
    }

    @Test
    void valuesGoToTextAndBack() {
        Map<String, String> v = new LinkedHashMap<>();
        v.put("renderDistance", "16");
        v.put("shaders.fastRendering", "off");
        v.put("entityDistanceScaling", "1.25");
        assertEquals(v, Goal.values(Goal.text(v)));
        assertTrue(Goal.values("").isEmpty());
        assertTrue(Goal.values(";;x;=3").isEmpty(), "a file somebody has written in by hand");
    }
}
