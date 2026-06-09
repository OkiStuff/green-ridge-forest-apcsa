package utils.tasks;

public class Tasks
{
	private Tasks() {}
	
	public static void dispatch(Runnable task)
	{
		Thread.ofVirtual().start(task);
	}
}