package utils.console.frontends;

import utils.console.Console;
import utils.console.ConsoleEntry;

import java.io.Closeable;
import java.io.InputStream;
import java.util.Scanner;


public class ConsoleTextFrontend extends ConsoleFrontend implements Closeable
{
	private final Scanner scanner;
	
	public ConsoleTextFrontend()
	{
		this(System.in);
	}
	
	public ConsoleTextFrontend(InputStream input)
	{
		this.scanner = new Scanner(input);
	}

	@Override
	public void update(Console console)
	{
		String input = this.scanner.nextLine();
		
		if (!input.isBlank())
		{
			console.execute(input);
		}
	}

	@Override
	public void render(Console console)
	{
		this.clear();
		
		for (ConsoleEntry entry : console.getHistory())
		{
			System.out.println(entry.contents());
		}
	}

	@Override
	public void close()
	{
		this.scanner.close();
	}
	
	private void clear()
	{
		System.out.print("\033[H\033[2J");
		System.out.flush();
	}
}