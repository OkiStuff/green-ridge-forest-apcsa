package core;

import utils.helpers.FileReader;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.stream.Stream;

public class ShaderProcessor
{
	public static class GUI
	{
		 public static void show(ShaderProcessor compiler)
		 {
			 SwingUtilities.invokeLater(() -> run(compiler));
		 }
		 
		 private static void run(ShaderProcessor compiler)
		 {
			 JFrame frame = new JFrame("GRF Shader Compiler");
			 frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
			 frame.setSize(200, 100);
			 frame.setLocationRelativeTo(null);
			 
			 JDialog wait = new JDialog(frame, "Processing shaders, please wait...", true);
			 wait.setLayout(new BorderLayout());
			 wait.setSize(200, 100);
			 wait.setLocationRelativeTo(frame);
			 
			 SwingWorker<Void, Void> worker = new SwingWorker<Void, Void>()
			 {
				 @Override
				 protected Void doInBackground() throws Exception
				 {
					 while (compiler.isFinished())
					 {
						 Thread.sleep(500);
					 }
					 
					 return null;
				 }

				 @Override
				 protected void done()
				 {
					 wait.dispose();
					 JOptionPane.showMessageDialog(frame, "Shaders processed, press OK to launch GRF");
				 }
			 };
			 
			 worker.execute();
			 wait.setVisible(true);
		 }
	}
	
	private boolean finished;
	
	public ShaderProcessor()
	{
		this.finished = false;
	}
	
	public boolean isFinished()
	{
		return this.finished;
	}
	
	public void start()
	{
		GUI.show(this);
		
		Arrays.stream(FileReader.getAllFilesWithExtension("assets/shaders", ".glsl"))
				.filter(this::checkCRLF)
				.forEach((f) ->
				{
					try
					{
						String content = Files.readString(f.toPath(), StandardCharsets.UTF_8);
						content = content.replace("\r\n", "\n");
						Files.writeString(f.toPath(), content, StandardCharsets.UTF_8);
					}
					
					catch (IOException e)
					{
						throw new RuntimeException(e);
					}
				});
		
		this.finished = true;
	}
	
	private boolean checkCRLF(File file)
	{
		try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(file)))
		{
			int curr;
			int prev = -1;
			
			do
			{
				curr = bis.read();
				
				if (curr == '\n')
				{
					return prev == '\r';
				}
				
				prev = curr;
			} while (curr != -1);
		}
		
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}

		return false;
	}
}