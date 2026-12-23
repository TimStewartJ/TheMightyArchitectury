package com.timmie.mightyarchitect.control.phase;

import com.timmie.mightyarchitect.foundation.utility.Keyboard;
import com.timmie.mightyarchitect.foundation.compat.McCompat;
import com.google.common.collect.ImmutableList;
import com.mojang.blaze3d.vertex.PoseStack;
import com.timmie.mightyarchitect.MightyClient;
import com.timmie.mightyarchitect.control.compose.planner.Tools;
import com.timmie.mightyarchitect.control.storage.ClientSettings;
import com.timmie.mightyarchitect.foundation.utility.Mouse;
import com.timmie.mightyarchitect.foundation.utility.ShaderManager;
import com.timmie.mightyarchitect.foundation.utility.Shaders;
import com.timmie.mightyarchitect.gui.ToolSelectionScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
//? if >=26 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.KeyEvent;
//?} else if >=1.21.10 {
/*import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.KeyEvent;
*///?} else if >=1.20 {
/*import net.minecraft.client.gui.GuiGraphics;
*///?} else {
/*import com.timmie.mightyarchitect.foundation.gui.GuiGraphics;
*///?}
import com.timmie.mightyarchitect.foundation.MightyBuffers;
import org.apache.commons.lang3.ArrayUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public class PhaseComposing extends PhaseBase implements IRenderGameOverlay {

	private Tools activeTool;
	private ToolSelectionScreen toolSelection;

	@Override
	public void whenEntered() {
		activeTool = Tools.Room;
		activeTool.getTool()
			.init();
		List<Tools> groundPlanningTools = Tools.getGroundPlanningTools();

		if (!getModel().getTheme()
			.getStatistics().hasTowers)
			groundPlanningTools.remove(Tools.Cylinder);

		toolSelection = new ToolSelectionScreen(groundPlanningTools, this::equipTool);
		if (ClientSettings.blueprintView())
			ShaderManager.setActiveShader(Shaders.Blueprint);
	}

	private void equipTool(Tools tool) {
		if (tool == activeTool)
			return;
		activeTool = tool;
		activeTool.getTool()
			.init();
	}

	@Override
	public void update() {
		activeTool.getTool()
			.updateSelection();
		toolSelection.update();
		activeTool.getTool()
			.tickGroundPlanOutlines();
		activeTool.getTool()
			.tickToolOutlines();
	}

	@Override
	public void onClick(int button) {
		if (button != Mouse.RIGHT)
			return;
		String message = activeTool.getTool()
			.handleRightClick();
		sendStatusMessage(message);
	}

	@Override
	public void onKey(int key, boolean released) {
		//? if >=1.21.10 {
		KeyEvent keyEvent = Keyboard.press(key);
		if (MightyClient.TOOL_MENU.matches(keyEvent)) {
		//?} else {
		/*if (MightyClient.TOOL_MENU.matches(key, 0)) {
		*///?}
			if (released && toolSelection.focused) {
				toolSelection.focused = false;
				toolSelection.onClose();
			}

			if (!released && !toolSelection.focused)
				toolSelection.focused = true;

			return;
		}

		if (released)
			return;

		if (toolSelection.focused) {
			Optional<KeyMapping> mapping = Arrays.stream(Minecraft.getInstance().options.keyHotbarSlots)
				//? if >=1.21.10 {
				.filter(keyMapping -> keyMapping.matches(keyEvent))
				//?} else {
				/*.filter(keyMapping -> keyMapping.matches(key, 0))
				*///?}
				.findFirst();
			if (mapping.isEmpty())
				return;

			toolSelection.select(ArrayUtils.indexOf(Minecraft.getInstance().options.keyHotbarSlots, mapping.get()));

			return;
		}

		activeTool.getTool()
			.handleKeyInput(key);
	}

	@Override
	public boolean onScroll(int amount) {
		if (toolSelection.focused) {
			toolSelection.cycle(amount);
			return true;
		}

		return activeTool.getTool()
			.handleMouseWheel(amount);
	}

	@Override
	public void render(PoseStack ms, MightyBuffers buffer) {}

	@Override
	public String cancellableAction() {
		return activeTool.getTool()
			.cancellableAction();
	}

	// The open tool wheel comes first, though the hint does not offer it: the wheel is held open with
	// Alt, and Alt+Esc belongs to the window manager on some desktops.
	@Override
	public boolean cancelAction() {
		if (toolSelection.focused) {
			toolSelection.cancel();
			return true;
		}
		return activeTool.getTool()
			.cancelAction();
	}

	@Override
	public void whenExited() {
		ShaderManager.stopUsingShaders();
	}

	@Override
	//? if >=26 {
	public void renderGameOverlay(GuiGraphicsExtractor ms, float partialTicks) {
	//?} else {
	/*public void renderGameOverlay(GuiGraphics ms, float partialTicks) {
	*///?}
		if (McCompat.currentScreen(Minecraft.getInstance()) != null)
			return;

		toolSelection.renderPassive(ms, Minecraft.getInstance()
			//? if >=1.21.4 {
			.getDeltaTracker().getGameTimeDeltaPartialTick(true));
			//?} else if >=1.21 {
			/*.getTimer().getGameTimeDeltaPartialTick(true));
			*///?} else {
			/*.getDeltaFrameTime());
			*///?}
		activeTool.getTool()
			.renderOverlay(ms);
	}

	@Override
	public List<String> getToolTip() {
		return ImmutableList.of(
			"Draw the layout of your build, adding rooms, towers and other. Modify their position, size and roof using the Tools.");
	}

}
