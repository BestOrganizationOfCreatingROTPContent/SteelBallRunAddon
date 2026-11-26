package com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.client.renderer;

import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

import javax.annotation.Nullable;

import com.bocrc.ripples_balls.RipplesAddon;
import com.bocrc.ripples_balls.client.entityanim._animbase.SmoothAnimTransition;
import com.bocrc.ripples_balls.init.power.AddonStands;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersFlyableMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersMinion;
import com.bocrc.ripples_balls.jojoimpl.stands.scary_monsters.entity.minions.ScaryMonstersSwimmableMinion;
import com.github.standobyte.jojo.client.entityanim.RotpAnimDefinition;
import com.github.standobyte.jojo.client.entityanim.molang.AnimMolangQuery.AnimMolangVariables;
import com.github.standobyte.jojo.client.entityanim.pose.AnimFramePose;
import com.github.standobyte.jojo.client.entityrender.LoadedModel;
import com.github.standobyte.jojo.client.entityrender.entities.SimpleEntityModel;
import com.github.standobyte.jojo.client.standskin.StandSkin;
import com.github.standobyte.jojo.client.standskin.StandSkinsLoader;
import com.github.standobyte.jojo.powersystem.entityaction.ActionAnimIdentifier;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.GlowItemFrame;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.phys.Vec3;

public class ScaryMonstersMinionRenderer<T extends ScaryMonstersMinion> extends EntityRenderer<T> {
	private static final Map<String, ResourceLocation> PAINTED_TEXTURES = new HashMap<>();
	private static final Map<ScaryMonstersMinion, SmoothAnimTransition> _anims = new WeakHashMap<>();

	private final ResourceLocation modelPath;
	private final ResourceLocation texturePath;
	private final float baseShadowRadius;

	public ScaryMonstersMinionRenderer(EntityRendererProvider.Context context, String minionType, float shadowRadius) {
		super(context);
		this.modelPath = RipplesAddon.resLoc("scary_monsters_minion_" + minionType);
		this.texturePath = RipplesAddon.resLoc("textures/scary_monsters_minion_" + minionType + ".png");
		this.baseShadowRadius = shadowRadius;
	}

	@Override
	public void render(T entity, float yRotation, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		StandSkin skin = getSkin(entity);
		LoadedModel loadedModel = skin != null ? skin.getModel(modelPath) : null;
		if (loadedModel == null || entity.isInvisible()) return;
		SimpleEntityModel<T> model = loadedModel.getMainModel(modelDef -> new SimpleEntityModel<>(modelDef.bakeRoot()));
		float scale = entity.getScale();
		shadowRadius = baseShadowRadius * scale;
		int fuse = entity.getFuse();
		if (fuse >= 0 && fuse - partialTick + 1 < 10) {
			float swell = Mth.clamp(1 - (fuse - partialTick + 1) / 10F, 0, 1);
			swell *= swell;
			scale *= 1 + swell * swell * 0.3F;
		}

		poseStack.pushPose();
		poseStack.mulPose(Axis.YP.rotationDegrees(180 - Mth.rotLerp(partialTick, entity.yBodyRotO, entity.yBodyRot)));
		if (entity.deathTime > 0) {
			float deathFlip = Mth.sqrt((entity.deathTime + partialTick - 1) / 20F * 1.6F);
			poseStack.mulPose(Axis.ZP.rotationDegrees(Math.min(deathFlip, 1) * 90));
		}
		else if (entity instanceof ScaryMonstersSwimmableMinion && entity.isInWater()) {
			float halfHeight = entity.getBbHeight() / 2;
			poseStack.translate(0, halfHeight, 0);
			poseStack.mulPose(Axis.XP.rotationDegrees(-Mth.lerp(partialTick, entity.xRotO, entity.getXRot())));
			poseStack.translate(0, -halfHeight, 0);
		}
		poseStack.scale(-scale, -scale, scale);
		poseStack.translate(0, -1.501, 0);

		model.root().getAllParts().forEach(ModelPart::resetPose);
		animate(entity, skin, model, partialTick);
		float mouthOpen = Mth.lerp(partialTick, entity.mouthOpenO, entity.mouthOpen);
		if (mouthOpen > 0) {
			RotpAnimDefinition mouthAnim = skin.getAnimation(modelPath, ActionAnimIdentifier.getOrCreate("mouth_open"));
			if (mouthAnim != null) {
				applyAnim(mouthAnim, mouthOpen * 5, entity, model, partialTick);
			}
		}
		hideBittenOff(entity, skin, model, partialTick);

		if (entity.paintedTexture == null) {
			entity.paintedTexture = paintedTexture(entity, getTextureLocation(entity));
		}
		float whiteBlink = fuse >= 0 && fuse / 5 % 2 == 0 ? 1 : 0;
		model.renderToBuffer(poseStack, buffer.getBuffer(model.renderType(entity.paintedTexture)), packedLight, LivingEntityRenderer.getOverlayCoords(entity, whiteBlink), -1);
		poseStack.popPose();

		super.render(entity, yRotation, partialTick, poseStack, buffer, packedLight);
	}

	private void hideBittenOff(T entity, StandSkin skin, SimpleEntityModel<T> model, float partialTick) {
		if (entity.getBites() == 0) return;

		RotpAnimDefinition anim = skin.getAnimation(modelPath, ActionAnimIdentifier.getOrCreate("bitten_" + entity.getBites()));
		if (anim != null) {
			applyAnim(anim, 0, entity, model, partialTick);
		}
	}

	private void animate(T entity, StandSkin skin, SimpleEntityModel<T> model, float partialTick) {
		float ticks = entity.tickCount + partialTick;
		float animTicks = ticks;
		boolean flyable = entity instanceof ScaryMonstersFlyableMinion;

		RotpAnimDefinition attackAnim = skin.getAnimation(modelPath, ActionAnimIdentifier.getOrCreate(entity.attackAnim));
		float sinceAttack = ticks - entity.attackStartTick;
		boolean moving = entity.walkAnimation.speed(partialTick) > 0.1F;
		String animName;
		if (attackAnim != null && sinceAttack < attackAnim.lengthInSeconds * 20) {
			animName = entity.attackAnim;
			animTicks = sinceAttack;
		}
		else if (flyable) {
			if (entity.onGround()) {
				animName = moving ? "walk" : "idle";
			}
			else {
				double speed = entity.position().distanceTo(new Vec3(entity.xo, entity.yo, entity.zo));
				animName = speed > 0.3 ? "fly_fast" : speed > 0.08 ? "fly" : "fly_idle";
			}
		}
		else if (entity.isInWater()) {
			animName = moving ? "swim" : "swim_idle";
		}
		else if (!entity.onGround() && entity.fallDistance > 1) {
			animName = "fall";
		}
		else if (moving) {
			boolean run = entity.walkAnimation.speed(partialTick) > 0.7F;
			animName = run ? "run" : "walk";
			animTicks = entity.walkAnimation.position(partialTick) * (run ? 2.3F : 8F) / entity.getScale();
		}
		else {
			animName = "idle";
		}

		ActionAnimIdentifier animId = ActionAnimIdentifier.getOrCreate(animName);
		RotpAnimDefinition anim = skin.getAnimation(modelPath, animId);
		if (anim == null) return;

		SmoothAnimTransition smoothAnim = _anims.computeIfAbsent(entity, __ -> new SmoothAnimTransition());
		smoothAnim.transitionTicks = animName.equals(entity.attackAnim) ? 2 : 5;
		smoothAnim.setAnim(entity, animId, anim, ticks, partialTick);
		smoothAnim.animTicks = animTicks;
		smoothAnim.swingProgress = 0;
		AnimFramePose pose = new AnimFramePose();
		smoothAnim.calcAnimPose(pose, 0, 1, AnimMolangVariables.extract(entity, partialTick), null);
		RotpAnimDefinition.animate(model, pose);
	}

	private static void applyAnim(RotpAnimDefinition anim, float animTicks, ScaryMonstersMinion entity, SimpleEntityModel<?> model, float partialTick) {
		AnimFramePose pose = anim.calcAnimPose(anim.getAnimTime(animTicks), 1, AnimMolangVariables.extract(entity, partialTick), null);
		RotpAnimDefinition.animate(model, pose);
	}

	private static ResourceLocation paintedTexture(ScaryMonstersMinion entity, ResourceLocation minionTexture) {
		Minecraft mc = Minecraft.getInstance();
		ResourceLocation sourceTexture = null;
		int tint = -1;
		if (entity.sourceEntity != null) {
			Entity source = EntityType.create(entity.sourceEntity, entity.level()).orElse(null);
			if (source instanceof ItemEntity itemEntity) {
				sourceTexture = itemTexture(itemEntity.getItem(), entity);
			}
			else if (source instanceof ItemFrame frame) {
				sourceTexture = !frame.getItem().isEmpty() ? itemTexture(frame.getItem(), entity)
						: ResourceLocation.withDefaultNamespace(frame instanceof GlowItemFrame ? "textures/block/glow_item_frame.png" : "textures/block/item_frame.png");
			}
			else if (source != null) {
				sourceTexture = mc.getEntityRenderDispatcher().getRenderer(source).getTextureLocation(source);
			}
		}
		else if (entity.sourceBlock != null) {
			sourceTexture = entity.sourceBlock.getBlock() instanceof BedBlock bed ? getBedTexture(bed) : spriteTexture(mc.getBlockRenderer().getBlockModel(entity.sourceBlock).getParticleIcon());
			tint = mc.getBlockColors().getColor(entity.sourceBlock, entity.level(), entity.blockPosition(), 0);
		}
		else if (!entity.sourceItem.isEmpty()) {
			sourceTexture = itemTexture(entity.sourceItem, entity);
		}
		if (sourceTexture == null) return minionTexture;

		ResourceLocation source = sourceTexture;
		int sourceTint = tint;
		return PAINTED_TEXTURES.computeIfAbsent(minionTexture + "|" + sourceTexture + "|" + tint, key -> paint(minionTexture, source, sourceTint, key));
	}

	private static ResourceLocation paint(ResourceLocation minionTexture, ResourceLocation sourceTexture, int tint, String key) {
		long[] palette;
		try (NativeImage source = readImage(sourceTexture)) {
			if (source == null) return minionTexture;
			palette = new long[source.getWidth() * source.getHeight()];
			int count = 0;
			for (int y = 0; y < source.getHeight(); y++) {
				for (int x = 0; x < source.getWidth(); x++) {
					int abgr = source.getPixelRGBA(x, y);
					if ((abgr >>> 24) < 128) continue;
					int r = abgr & 255;
					int g = abgr >> 8 & 255;
					int b = abgr >> 16 & 255;
					if (tint != -1) {
						r = r * (tint >> 16 & 255) / 255;
						g = g * (tint >> 8 & 255) / 255;
						b = b * (tint & 255) / 255;
					}
					palette[count++] = (long) luminance(r, g, b) << 24 | (long) r << 16 | (long) g << 8 | b;
				}
			}
			if (count == 0) return minionTexture;
			palette = Arrays.copyOf(palette, count);
			Arrays.sort(palette);
		}

		NativeImage minion = readImage(minionTexture);
		if (minion == null) return minionTexture;
		int[] grayCount = new int[256];
		int grayTotal = 0;
		for (int y = 0; y < minion.getHeight(); y++) {
			for (int x = 0; x < minion.getWidth(); x++) {
				int abgr = minion.getPixelRGBA(x, y);
				if (!isGray(abgr)) continue;
				grayCount[abgr & 255]++;
				grayTotal++;
			}
		}

		int[] grayToColor = new int[256];
		int below = 0;
		for (int gray = 0; gray < 256; gray++) {
			if (grayCount[gray] == 0) continue;
			double percentile = (below + grayCount[gray] / 2.0) / grayTotal;
			long color = palette[Math.min((int) (percentile * palette.length), palette.length - 1)];
			grayToColor[gray] = (int) (color & 0xFFFFFF);
			below += grayCount[gray];
		}

		for (int y = 0; y < minion.getHeight(); y++) {
			for (int x = 0; x < minion.getWidth(); x++) {
				int abgr = minion.getPixelRGBA(x, y);
				if (!isGray(abgr)) continue;
				int rgb = grayToColor[abgr & 255];
				minion.setPixelRGBA(x, y, abgr & 0xFF000000 | (rgb & 255) << 16 | (rgb >> 8 & 255) << 8 | rgb >> 16 & 255);
			}
		}

		ResourceLocation painted = RipplesAddon.resLoc("minion_painted/" + Integer.toHexString(key.hashCode()));
		Minecraft.getInstance().getTextureManager().register(painted, new DynamicTexture(minion));
		return painted;
	}

	private static boolean isGray(int abgr) {
		if ((abgr >>> 24) < 128) return false;
		int r = abgr & 255;
		int g = abgr >> 8 & 255;
		int b = abgr >> 16 & 255;
		return Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b)) <= 12;
	}

	private static int luminance(int r, int g, int b) {
		return (r * 299 + g * 587 + b * 114) / 1000;
	}

	@Nullable
	private static NativeImage readImage(ResourceLocation texture) {
		Optional<Resource> resource = Minecraft.getInstance().getResourceManager().getResource(texture);
		if (resource.isEmpty()) return null;
		try (InputStream stream = resource.get().open()) {
			return NativeImage.read(stream);
		}
		catch (IOException e) {
			return null;
		}
	}

	private static ResourceLocation itemTexture(ItemStack item, Entity minion) {
		if (item.getItem() instanceof BlockItem blockItem && blockItem.getBlock() instanceof BedBlock bed)
			return getBedTexture(bed);
		return spriteTexture(Minecraft.getInstance().getItemRenderer().getModel(item, minion.level(), null, 0).getParticleIcon());
	}

	private static ResourceLocation getBedTexture(BedBlock bed) {
		return ResourceLocation.withDefaultNamespace("textures/entity/bed/" + bed.getColor().getName() + ".png");
	}

	private static ResourceLocation spriteTexture(TextureAtlasSprite sprite) {
		ResourceLocation name = sprite.contents().name();
		return ResourceLocation.fromNamespaceAndPath(name.getNamespace(), "textures/" + name.getPath() + ".png");
	}

	@Override
	public ResourceLocation getTextureLocation(T entity) {
		ResourceLocation texture = texturePath;
		StandSkin skin = getSkin(entity);
		return skin != null ? skin.getTexture(texture) : texture;
	}

	@Nullable
	private static StandSkin getSkin(ScaryMonstersMinion entity) {
		StandSkinsLoader skins = StandSkinsLoader.getInstance();
		if (entity.standSkin != null) return skins.getSkinFromId(entity.standSkin.standType(), entity.standSkin.standSkin());
		return skins.getDefaultSkin(AddonStands.SCARY_MONSTERS.getId());
	}
}
