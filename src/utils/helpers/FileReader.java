package utils.helpers;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Arrays;
import java.util.Scanner;

public class FileReader
{
	public static String readFile(File file) throws FileNotFoundException
	{
		StringBuilder stringBuilder = new StringBuilder();
		Scanner fileScanner = new Scanner(file);
		
		while (fileScanner.hasNextLine())
		{
			stringBuilder.append(fileScanner.nextLine()).append("\n");
		}
		
		return stringBuilder.toString();
	}

	public static File[] getAllFilesWithExtension(String directory, @SuppressWarnings("SameParameterValue") String extension)
	{
		File directoryFile = new File(directory);
		assert directoryFile.isDirectory();

		File[] files = directoryFile.listFiles();
		assert files != null;

		return Arrays.stream(files)
				.filter((f) -> f.getAbsolutePath().endsWith(extension))
				.toArray(File[]::new);
	}
	
	public static String[] getAllFilepathsWithExtension(String directory, @SuppressWarnings("SameParameterValue") String extension)
	{
		return Arrays.stream(getAllFilesWithExtension(directory, extension))
				.map(File::getAbsolutePath)
				.toArray(String[]::new);
	}
}