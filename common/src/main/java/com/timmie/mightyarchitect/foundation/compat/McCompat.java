package com.timmie.mightyarchitect.foundation.compat;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.vertex.BufferBuilder;
//? if >=1.21 {
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
//?} else {
/*
*///?}
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
// Vertex formats moved back to blaze3d in 26.4; primitive topology did not.
//? if >=26.4 {
/*import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.vertex.VertexFormat;
*///?} else if >=26.3 {
/*import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.vertex.VertexFormat;
*///?} else if >=26.2 {
/*import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.vertex.VertexFormat;
*///?} else {
import com.mojang.blaze3d.vertex.VertexFormat;
//?}
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else if >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
/*import com.timmie.mightyarchitect.foundation.gui.GuiGraphics;
*///?}
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/**
 * Shims for client API that moved between versions, chiefly in 26.2. Kept in one place so call
 * sites stay version-agnostic: many of them sit inside guarded arms already, and Stonecutter
 * cannot nest a guard inside a commented arm.
 */
public final class McCompat {

	private McCompat() {
	}

	public static Camera mainCamera(Minecraft mc) {
		//? if >=26.2 {
		/*return mc.gameRenderer.mainCamera();
		*///?} else {
		return mc.gameRenderer.getMainCamera();
		//?}
	}

	public static Vec3 cameraPos(Minecraft mc) {
		//? if >=26.2 {
		/*return mc.gameRenderer.mainCamera().position();
		*///?} else if >=1.21.11 {
		return mc.gameRenderer.getMainCamera().position();
		//?} else {
		/*return mc.gameRenderer.getMainCamera().getPosition();
		*///?}
	}

	/** The screen currently open, or null. 26.2 moved screen ownership from Minecraft to Gui. */
	public static Screen currentScreen(Minecraft mc) {
		//? if >=26.2 {
		/*return mc.gui.screen();
		*///?} else {
		return mc.screen;
		//?}
	}

	public static void setScreen(Minecraft mc, Screen screen) {
		//? if >=26.2 {
		/*// Minecraft.setScreenAndShow additionally forces a frame; Gui.setScreen is the plain setter.
		mc.gui.setScreen(screen);
		*///?} else {
		mc.setScreen(screen);
		//?}
	}

	public static boolean hasOverlay(Minecraft mc) {
		//? if >=26.2 {
		/*return mc.gui.overlay() != null;
		*///?} else {
		return mc.getOverlay() != null;
		//?}
	}

	public static void clearChat(Minecraft mc) {
		//? if >=26.2 {
		/*mc.gui.hud.getChat().clearMessages(true);
		*///?} else {
		mc.gui.getChat().clearMessages(true);
		//?}
	}

	/** 26.2 moved the main render target from Minecraft to GameRenderer. */	public static RenderTarget mainRenderTarget(Minecraft mc) {
		//? if >=26.2 {
		/*return mc.gameRenderer.mainRenderTarget();
		*///?} else {
		return mc.getMainRenderTarget();
		//?}
	}

	/**
	 * The camera's view rotation, ready to be multiplied onto a projection matrix.
	 * <p>
	 * 26 exposes this directly. 1.21 has {@code Camera.rotation()}, which maps camera space into
	 * world space, so the view rotation is its inverse. Before 1.21 that quaternion does not carry
	 * the 180 degree flip that turns Minecraft's world-space heading into the -Z-forward eye space,
	 * so the rotation is rebuilt the way {@code GameRenderer.renderLevel} does it: pitch about X,
	 * then yaw + 180 about Y.
	 */
	public static Matrix4f viewRotation(Camera camera) {
		//? if >=26 {
		return camera.getViewRotationMatrix(new Matrix4f());
		//?} else if >=1.21 {
		/*return new Matrix4f().rotation(camera.rotation())
			.invert();
		*///?} else {
		/*return new Matrix4f().rotateX(camera.getXRot() * ((float) Math.PI / 180f))
			.rotateY((camera.getYRot() + 180.0f) * ((float) Math.PI / 180f));
		*///?}
	}

	/** Draws unshadowed GUI text. 26 renamed {@code drawString} to {@code text}. */
	//? if >=26 {
	public static void drawText(GuiGraphicsExtractor gfx, Font font, String text, int x, int y, int color) {
		gfx.text(font, text, x, y, color, false);
	}
	//?} else {
	/*public static void drawText(GuiGraphics gfx, Font font, String text, int x, int y, int color) {
		gfx.drawString(font, text, x, y, color, false);
	}
	*///?}

	// 26.2 replaced VertexFormat.Mode with PrimitiveTopology (imported above, per version), and
	// ByteBufferBuilder does not exist at all before 1.21 - those nodes build their BufferBuilder
	// directly and never call this. The arms are flat because a guard cannot nest inside a
	// commented one.
	//? if >=26.2 {
	/*public static BufferBuilder quadBuffer(ByteBufferBuilder byteBuffer, VertexFormat format) {
		return new BufferBuilder(byteBuffer, PrimitiveTopology.QUADS, format);
	}
	*///?} else if >=1.21 {
	public static BufferBuilder quadBuffer(ByteBufferBuilder byteBuffer, VertexFormat format) {
		return new BufferBuilder(byteBuffer, VertexFormat.Mode.QUADS, format);
	}
	//?} else {
	/*
	*///?}

	/**
	 * A value that changes whenever block models are rebaked, and is otherwise stable.
	 * <p>
	 * Nothing tells a mod that F3+T happened without going through a loader's reload-listener API,
	 * which is three different APIs across thirteen versions. Sprite coordinates are baked into
	 * geometry, so anything holding baked geometry has to notice a rebake or keep drawing pixels
	 * from wherever the sprite used to sit in the atlas. Comparing this against the last value seen
	 * costs one map lookup per tick and needs no loader API at all.
	 * <p>
	 * Verified with javap across the matrix: {@code ModelManager.blockModelShaper} is final on
	 * every version that has it, so the shaper itself is not the token - the baked model behind it
	 * is, because the cache holding those is rebuilt from scratch on every reload. 26 has no
	 * {@code BlockModelShaper} at all, and its {@code blockStateModelSet} field is not final, so
	 * there the set is the token directly.
	 *
	 * @return an opaque token to compare by identity, or null before the first bake
	 */
	public static Object modelGeneration(Minecraft mc) {
		//? if >=26 {
		return mc.getModelManager()
			.getBlockStateModelSet();
		//?} else {
		/*return mc.getModelManager()
			.getBlockModelShaper()
			.getBlockModel(net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
		*///?}
	}

	public static int selectedHotbarSlot(LocalPlayer player) {
		//? if >=1.21.6 {
		return player.getInventory().getSelectedSlot();
		//?} else {
		/*return player.getInventory().selected;
		*///?}
	}

	/** Sends a slash command (without the slash) to the server the player is connected to. */
	public static void sendCommand(LocalPlayer player, String command) {
		//? if >=1.21.6 {
		player.connection.sendCommand(command);
		//?} else {
		/*player.connection.sendUnsignedCommand(command);
		*///?}
	}

	// 26.3 renamed PoseStack.mulPose(Quaternionfc) to rotate; mulPose only takes matrices there.
	public static void rotate(PoseStack ms, Quaternionf rotation) {
		//? if >=26.3 {
		/*ms.rotate(rotation);
		*///?} else {
		ms.mulPose(rotation);
		//?}
	}

	// VertexConsumer has a fourth UV channel from 26.3. Nothing in vanilla writes to it yet, but a
	// consumer that records and replays calls has to pass it on.
	public static void setUv3(VertexConsumer consumer, float u, float v) {
		//? if >=26.3 {
		/*consumer.setUv3(u, v);
		*///?}
	}

	// From 26.3 typed characters only exist while SDL text input is switched on, and vanilla switches
	// it on for a focused text field and nothing else. The mod's screens read their shortcuts from
	// charTyped with no text field in sight - G, then 1 to pick a theme - so while one is open it
	// asks for text input itself. It asks again every tick because a text field inside the screen
	// takes ownership when it gains focus and would switch it off on losing it. Before 26.3
	// characters always arrive and there is nothing to ask for.
	public static void keepTextInput(Screen screen) {
		//? if >=26.3 {
		/*Minecraft.getInstance().textInputManager().startTextInput(screen);
		*///?}
	}

	public static void releaseTextInput(Screen screen) {
		//? if >=26.3 {
		/*Minecraft.getInstance().textInputManager().stopTextInput(screen);
		*///?}
	}

	// Util moved packages at 1.21.11, and 26.3 took "show this in the file manager" off Util.OS
	// and gave it to Blaze3D.
	public static void openFolder(java.nio.file.Path folder) {
		//? if >=26.3 {
		/*com.mojang.blaze3d.Blaze3D.openPath(folder);
		*///?} else if >=1.21.11 {
		net.minecraft.util.Util.getPlatform().openFile(folder.toFile());
		//?} else {
		/*net.minecraft.Util.getPlatform().openFile(folder.toFile());
		*///?}
	}

	public static StructureTemplate loadStructure(net.minecraft.world.level.Level level, net.minecraft.nbt.CompoundTag tag) {
		var blocks = level.holderLookup(net.minecraft.core.registries.Registries.BLOCK);
		//? if >=26.4 {
		/*return StructureTemplate.load(blocks, tag);
		*///?} else {
		StructureTemplate template = new StructureTemplate();
		template.load(blocks, tag);
		return template;
		//?}
	}

	// StructureBlockInfo became a record in 1.20; before that its position and state were public
	// fields. Used by the player journey to read a saved schematic back.
	public static BlockPos structureInfoPos(StructureTemplate.StructureBlockInfo info) {
		//? if >=1.20 {
		return info.pos();
		//?} else {
		/*return info.pos;
		*///?}
	}

	public static BlockState structureInfoState(StructureTemplate.StructureBlockInfo info) {
		//? if >=1.20 {
		return info.state();
		//?} else {
		/*return info.state;
		*///?}
	}
}
