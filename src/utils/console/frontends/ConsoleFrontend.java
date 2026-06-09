package utils.console.frontends;

import utils.console.Console;

public abstract class ConsoleFrontend
{
	public abstract void update(Console console);
	public abstract void render(Console console);
}