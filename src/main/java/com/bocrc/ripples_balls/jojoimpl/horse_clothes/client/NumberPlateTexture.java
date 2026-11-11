package com.bocrc.ripples_balls.jojoimpl.horse_clothes.client;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.horse_clothes.NumberPlate;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.animal.camel.Camel;

import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

public class NumberPlateTexture {
    public static Map<String, ResourceLocation> paintedTextures = new HashMap<>();

    public static ResourceLocation getModelId(Mob mount) {
        return RipplesAddon.resLoc((mount instanceof Camel ? "camel" : mount instanceof Pig ? "pig" : "horse") + "/number_plate");
    }

    public static ResourceLocation getTexture(Mob mount, NumberPlate plate) {
        return paint(RipplesAddon.resLoc("textures/clothes/" + (mount instanceof Camel ? "camel" : mount instanceof Pig ? "pig" : "horse") + "/number_plate.png"), plate);
    }

    public static ResourceLocation getIconTexture(NumberPlate plate) {
        return paint(RipplesAddon.resLoc("textures/item/number_plate.png"), plate);
    }

    private static final String[][] DIGITS = {
            { "###", "#.#", "#.#", "#.#", "###" },
            { ".#.", "##.", ".#.", ".#.", "###" },
            { "###", "..#", "###", "#..", "###" },
            { "###", "..#", "###", "..#", "###" },
            { "#.#", "#.#", "###", "..#", "..#" },
            { "###", "#..", "###", "..#", "###" },
            { "###", "#..", "###", "#.#", "###" },
            { "###", "..#", "..#", "..#", "..#" },
            { "###", "#.#", "###", "#.#", "###" },
            { "###", "#.#", "###", "..#", "###" }
    };

    public static ResourceLocation paint(ResourceLocation template, NumberPlate plate) {
        String key = template + "|" + plate;
        if (paintedTextures.containsKey(key)) return paintedTextures.get(key);

        NativeImage image;
        try (InputStream stream = Minecraft.getInstance().getResourceManager().getResource(template).get().open()) {
            image = NativeImage.read(stream);
        } catch (Exception e) {
            return template;
        }

        int plateColor = 0xFE000000 | (plate.plate() & 255) << 16 | (plate.plate() & 0xFF00) | plate.plate() >> 16 & 255;
        int textColor = 0xFE000000 | (plate.text() & 255) << 16 | (plate.text() & 0xFF00) | plate.text() >> 16 & 255;
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                int pixel = image.getPixelRGBA(x, y);

                if (pixel == 0xFFFF00FF) {
                    int right = x;
                    while (right + 1 < image.getWidth() && image.getPixelRGBA(right + 1, y) == 0xFFFF00FF) right++;
                    int bottom = y;
                    while (bottom + 1 < image.getHeight() && image.getPixelRGBA(x, bottom + 1) == 0xFFFF00FF) bottom++;
                    for (int fy = y; fy <= bottom; fy++) {
                        for (int fx = x; fx <= right; fx++) {
                            image.setPixelRGBA(fx, fy, plateColor);
                        }
                    }

                    int numberWidth = plate.number().length() * 4 - 1;
                    if (numberWidth > right - x + 1 || bottom - y + 1 < 5) continue;
                    int left = x + (right - x + 1 - numberWidth) / 2;
                    int top = y + (bottom - y + 1 - 5) / 2;
                    for (int i = 0; i < plate.number().length(); i++) {
                        char digit = plate.number().charAt(i);
                        if (digit < '0' || digit > '9') continue;
                        for (int row = 0; row < 5; row++) {
                            for (int column = 0; column < 3; column++) {
                                if (DIGITS[digit - '0'][row].charAt(column) == '#') {
                                    image.setPixelRGBA(left + i * 4 + column, top + row, textColor);
                                }
                            }
                        }
                    }
                } else if (pixel == 0xFF800080) {
                    image.setPixelRGBA(x, y, 0xFF000000
                            | (plate.plate() & 255) * 170 / 200 << 16
                            | (plate.plate() >> 8 & 255) * 170 / 200 << 8
                            | (plate.plate() >> 16 & 255) * 170 / 200);
                } else if ((pixel >>> 24) == 255 && (pixel & 255) == (pixel >> 8 & 255) && (pixel & 255) == (pixel >> 16 & 255)) {
                    int gray = pixel & 255;
                    image.setPixelRGBA(x, y, pixel & 0xFF000000
                            | Math.min(255, (plate.cloth() & 255) * gray / 200) << 16
                            | Math.min(255, (plate.cloth() >> 8 & 255) * gray / 200) << 8
                            | Math.min(255, (plate.cloth() >> 16 & 255) * gray / 200));
                }
            }
        }

        ResourceLocation painted = RipplesAddon.resLoc("number_plate/" + Integer.toHexString(key.hashCode()));
        Minecraft.getInstance().getTextureManager().register(painted, new DynamicTexture(image));
        paintedTextures.put(key, painted);
        return painted;
    }
}
