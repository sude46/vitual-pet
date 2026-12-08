package com.petdiary.model;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 宠物装扮目录：后端校验与 JSP 选项共用一份数据，避免两处清单漂移。
 * 3D 几何体仍需在 pet-room.js 中按 key 实现，这是渲染细节。
 */
public final class PetCatalog {

    public static final List<Option> ACCESSORIES = List.of(
            new Option("bow", "蝴蝶结"),
            new Option("beret", "贝雷帽"),
            new Option("straw", "小草帽"),
            new Option("wreath", "花环"),
            new Option("star", "星星发夹"),
            new Option("party", "派对帽"),
            new Option("halo", "光环"),
            new Option("earmuffs", "耳罩"),
            new Option("flower", "耳边小花"),
            new Option("glasses", "圆框眼镜"),
            new Option("sunglasses", "墨镜"),
            new Option("bell", "铃铛"),
            new Option("scarf", "围巾"),
            new Option("bowtie", "领结"),
            new Option("medal", "奖牌"),
            new Option("cape", "披风"),
            new Option("wings", "小翅膀"),
            new Option("backpack", "小书包"),
            new Option("bib", "围兜")
    );

    public static final List<Option> COLLARS = List.of(
            new Option("peach", "蜜桃"),
            new Option("mint", "薄荷"),
            new Option("sky", "天蓝"),
            new Option("butter", "奶油"),
            new Option("lavender", "薰衣草"),
            new Option("red", "莓红")
    );

    public static final List<Option> PROPS = List.of(
            new Option("ball", "小球"),
            new Option("yarn", "毛线球"),
            new Option("frame", "相框"),
            new Option("garland", "彩旗")
    );

    private static final Set<String> ACCESSORY_KEYS = keys(ACCESSORIES);
    private static final Set<String> COLLAR_KEYS = keys(COLLARS);
    private static final Set<String> PROP_KEYS = keys(PROPS);

    private PetCatalog() {
    }

    public static Set<String> accessoryKeys() {
        return ACCESSORY_KEYS;
    }

    public static Set<String> collarKeys() {
        return COLLAR_KEYS;
    }

    public static Set<String> propKeys() {
        return PROP_KEYS;
    }

    private static Set<String> keys(List<Option> options) {
        return options.stream().map(Option::getKey).collect(Collectors.toUnmodifiableSet());
    }

    public static class Option {
        private final String key;
        private final String label;

        public Option(String key, String label) {
            this.key = key;
            this.label = label;
        }

        public String getKey() {
            return key;
        }

        public String getLabel() {
            return label;
        }
    }
}
