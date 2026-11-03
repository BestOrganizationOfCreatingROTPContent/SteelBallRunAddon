package com.bocrc.ripples_balls.jojoimpl.body_parts.client;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.jojoimpl.body_parts.BodyPartType;
import com.github.standobyte.v1_21_4_stuff.missingmethods.Model_1_21_2plus;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public class BodyPartsModelParser {
	public static class ParsedModel {
		public final Map<BodyPartType, List<ModelPart>> parts = new EnumMap<>(BodyPartType.class);
		@Nullable public ModelPart crossedArms;
		public boolean quadruped;
		public float legLength;

		public Set<BodyPartType> getDetachableParts() {
			return parts.isEmpty() ? EnumSet.noneOf(BodyPartType.class) : EnumSet.copyOf(parts.keySet());
		}

		public List<ModelPart> getModelParts(BodyPartType type) {
			return parts.getOrDefault(type, Collections.emptyList());
		}
	}

	private static final ParsedModel NOT_PARSED = new ParsedModel();
	private static final Map<Model, ParsedModel> CACHE = new WeakHashMap<>();

	public static ParsedModel parse(Model model) {
		return CACHE.computeIfAbsent(model, BodyPartsModelParser::parseModel);
	}

	@Nullable
	public static ParsedModel parse(EntityRenderer<?> renderer) {
		if (renderer instanceof LivingEntityRenderer<?, ?> livingRenderer && livingRenderer.getModel() != null) {
			return parse(livingRenderer.getModel());
		}
		return null;
	}

	public static Set<BodyPartType> getDetachableParts(Entity entity) {
		ParsedModel parsed = parse(Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(entity));
		return parsed != null ? parsed.getDetachableParts() : EnumSet.noneOf(BodyPartType.class);
	}

	public static Map<EntityType<?>, Set<BodyPartType>> parseAllEntityTypes() {
		Map<EntityType<?>, Set<BodyPartType>> result = new HashMap<>();
		for (var entry : Minecraft.getInstance().getEntityRenderDispatcher().renderers.entrySet()) {
			try {
				ParsedModel parsed = parse(entry.getValue());
				if (parsed != null && !parsed.parts.isEmpty()) {
					result.put(entry.getKey(), parsed.getDetachableParts());
				}
			} catch (Exception e) {
				RipplesAddon.getLogger().warn("Couldn't parse the model of {} for body parts", entry.getKey(), e);
			}
		}
		return result;
	}


	private static final String[] HEAD_NAMES = { "head" };
	private static final String[] HEAD_EXTRA = { "hat", "headwear" };
	private static final String[] LEFT_ARM_NAMES = { "left_arm", "left_front_leg", "left_wing" };
	private static final String[] LEFT_ARM_EXTRA = { "left_sleeve", "left_arm_slim", "left_middle_front_leg" };
	private static final String[] RIGHT_ARM_NAMES = { "right_arm", "right_front_leg", "right_wing" };
	private static final String[] RIGHT_ARM_EXTRA = { "right_sleeve", "right_arm_slim", "right_middle_front_leg" };
	private static final String[] LEFT_LEG_NAMES = { "left_leg", "left_hind_leg" };
	private static final String[] LEFT_LEG_EXTRA = { "left_pants", "left_middle_hind_leg" };
	private static final String[] RIGHT_LEG_NAMES = { "right_leg", "right_hind_leg" };
	private static final String[] RIGHT_LEG_EXTRA = { "right_pants", "right_middle_hind_leg" };

	private static ParsedModel parseModel(Model model) {
		Map<String, ModelPart> named = collectNamedParts(model);
		if (named.isEmpty()) return NOT_PARSED;

		ParsedModel parsed = new ParsedModel();
		List<ModelPart> head = findPart(named, HEAD_NAMES, HEAD_EXTRA);
		if (head != null) {
			parsed.parts.put(BodyPartType.HEAD, head);
		}

		List<ModelPart> leftArm = findPart(named, LEFT_ARM_NAMES, LEFT_ARM_EXTRA);
		List<ModelPart> rightArm = findPart(named, RIGHT_ARM_NAMES, RIGHT_ARM_EXTRA);
		if (leftArm != null && rightArm != null) {
			parsed.parts.put(BodyPartType.LEFT_ARM, leftArm);
			parsed.parts.put(BodyPartType.RIGHT_ARM, rightArm);
			ModelPart arms = named.get("arms");
			if (arms != null && hasCubes(arms)) {
				parsed.crossedArms = arms;
			}
		}

		List<ModelPart> leftLeg = findPart(named, LEFT_LEG_NAMES, LEFT_LEG_EXTRA);
		List<ModelPart> rightLeg = findPart(named, RIGHT_LEG_NAMES, RIGHT_LEG_EXTRA);
		if (leftLeg != null && rightLeg != null) {
			parsed.parts.put(BodyPartType.LEFT_LEG, leftLeg);
			parsed.parts.put(BodyPartType.RIGHT_LEG, rightLeg);
			parsed.quadruped = named.get("left_leg") != leftLeg.get(0);
			parsed.legLength = getHeight(leftLeg.get(0)) / 16;
		}
		return parsed;
	}

	private static float getHeight(ModelPart part) {
		if (part.cubes.isEmpty()) return 0;
		float minY = Float.MAX_VALUE;
		float maxY = -Float.MAX_VALUE;
		for (ModelPart.Cube cube : part.cubes) {
			minY = Math.min(minY, cube.minY);
			maxY = Math.max(maxY, cube.maxY);
		}
		return maxY - minY;
	}

	@Nullable
	private static List<ModelPart> findPart(Map<String, ModelPart> named, String[] names, String[] extraNames) {
		ModelPart main = null;
		for (String name : names) {
			ModelPart part = named.get(name);
			if (part != null && hasCubes(part)) {
				main = part;
				break;
			}
		}
		if (main == null) return null;

		List<ModelPart> parts = new ArrayList<>();
		parts.add(main);
		for (String name : extraNames) {
			ModelPart part = named.get(name);
			if (part != null && !parts.contains(part) && !isDescendant(main, part)) {
				parts.add(part);
			}
		}
		return parts;
	}

	private static Map<String, ModelPart> collectNamedParts(Model model) {
		Map<String, ModelPart> named = new HashMap<>();
		ModelPart root = null;
		if (model instanceof HierarchicalModel<?> hierarchical) {
			root = hierarchical.root();
		}
		else if (model instanceof EntityModel<?>) {
			root = ((Model_1_21_2plus) model).jojo_ripples$root();
		}
		if (root != null) {
			putChildren(root, named);
		}

		for (Class<?> clazz = model.getClass(); clazz != null && clazz != Model.class; clazz = clazz.getSuperclass()) {
			for (Field field : clazz.getDeclaredFields()) {
				if (Modifier.isStatic(field.getModifiers()) || !ModelPart.class.isAssignableFrom(field.getType())) continue;
				try {
					field.setAccessible(true);
					ModelPart part = (ModelPart) field.get(model);
					if (part != null) {
						named.putIfAbsent(camelToSnake(field.getName()), part);
						putChildren(part, named);
					}
				} catch (ReflectiveOperationException | RuntimeException e) {
					RipplesAddon.getLogger().debug("Couldn't read the model field {} of {}", field.getName(), clazz.getName());
				}
			}
		}
		return named;
	}

	private static void putChildren(ModelPart part, Map<String, ModelPart> dest) {
		for (var child : part.children.entrySet()) {
			dest.putIfAbsent(child.getKey(), child.getValue());
			putChildren(child.getValue(), dest);
		}
	}

	private static boolean hasCubes(ModelPart part) {
		if (!part.cubes.isEmpty()) return true;
		for (ModelPart child : part.children.values()) {
			if (hasCubes(child)) return true;
		}
		return false;
	}

	private static boolean isDescendant(ModelPart parent, ModelPart part) {
		for (ModelPart child : parent.children.values()) {
			if (child == part || isDescendant(child, part)) return true;
		}
		return false;
	}

	private static String camelToSnake(String name) {
		StringBuilder builder = new StringBuilder(name.length() + 4);
		for (int i = 0; i < name.length(); i++) {
			char c = name.charAt(i);
			if (Character.isUpperCase(c)) {
				if (i > 0) builder.append('_');
				builder.append(Character.toLowerCase(c));
			}
			else {
				builder.append(c);
			}
		}
		return builder.toString();
	}
}
