package game;

import assets.Sounds;
import dev.pikostudios.muzzle.bridge.Applet;
import dev.pikostudios.muzzle.bridge.Input;
import engine.world.Engine;
import utils.helpers.Random;

public class InputManager
{
	private static final float CAMERA_MOUSE_YAW_SPEED = 1 / 20f;
	private static final float CAMERA_KEYBOARD_YAW_SPEED = 100f;
	private static final float CAMERA_MOVEMENT_SPEED = 5f;
	private static final float FOOTSTEP_INTERVAL = 0.5f; // Time between footsteps in seconds

	private static float cameraAngle = 0f;
	private static double previousMousePosition = Double.NaN;

	private static boolean lockInput;

	private static float footstepTimer = 0f;
	private static boolean wasMoving = false;

	private InputManager() {}

	public static void init(Applet applet)
	{
		Input.setCursorState(applet, Input.CURSOR_STATE_DISABLED);
	}

	public static void cameraControls(Applet applet)
	{
		if (lockInput)
		{
			return;
		}

		if (Input.keyPressed(applet, Input.KEY_LEFT))
		{
			cameraAngle = (cameraAngle - (CAMERA_KEYBOARD_YAW_SPEED * (float)applet.getDeltaTime())) % 360;
			Engine.setCameraAngle(cameraAngle);
		}

		if (Input.keyPressed(applet, Input.KEY_RIGHT))
		{
			cameraAngle = (cameraAngle + (CAMERA_KEYBOARD_YAW_SPEED * (float)applet.getDeltaTime())) % 360;
			Engine.setCameraAngle(cameraAngle);
		}

		double mousePosition = Input.getMouseX(applet);

		if (!Double.isNaN(previousMousePosition))
		{
			cameraAngle -= (float)(previousMousePosition - mousePosition) * CAMERA_MOUSE_YAW_SPEED;
			Engine.setCameraAngle(cameraAngle);
		}

		previousMousePosition = mousePosition;
	}

	public static void movementControls(Applet applet, Player player)
	{
		if (lockInput)
		{
			return;
		}

		boolean isMoving = false;

		if (Input.keyPressed(applet, Input.KEY_W))
		{
			Engine.setCameraPosition(player.moveForward(cameraAngle, applet.getDeltaTime()));
			isMoving = true;
		}

		if (Input.keyPressed(applet, Input.KEY_S))
		{
			Engine.setCameraPosition(player.moveBackwards(cameraAngle, applet.getDeltaTime()));
			isMoving = true;
		}

		if (Input.keyPressed(applet, Input.KEY_A))
		{
			Engine.setCameraPosition(player.moveLeft(cameraAngle, applet.getDeltaTime()));
			isMoving = true;
		}

		if (Input.keyPressed(applet, Input.KEY_D))
		{
			Engine.setCameraPosition(player.moveRight(cameraAngle, applet.getDeltaTime()));
			isMoving = true;
		}

		handleFootsteps(applet, isMoving);
	}

	private static void handleFootsteps(Applet applet, boolean isMoving)
	{
		if (isMoving)
		{
			if (!wasMoving)
			{
				playFootstep();
				footstepTimer = 0f;
			}
			else
			{
				footstepTimer += applet.getDeltaTime();

				if (footstepTimer >= FOOTSTEP_INTERVAL)
				{
					playFootstep();
					footstepTimer = 0f;
				}
			}
		}
		else
		{
			footstepTimer = 0f;
		}

		wasMoving = isMoving;
	}

	private static void playFootstep()
	{
		float pitch = Random.random(0.85f, 1.15f);
		Sounds.forestStep.play(pitch, 0.2f);
	}

	public static void lockInput(Applet applet)
	{
		lockInput = true;
//     Input.setCursorState(applet, Input.CURSOR_STATE_NORMAL);
	}

	public static void unlockInput(Applet applet)
	{
		lockInput = false;
//     Input.setCursorState(applet, Input.CURSOR_STATE_DISABLED);
	}
}