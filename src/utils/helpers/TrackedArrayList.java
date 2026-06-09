package utils.helpers;

import java.util.ArrayList;

public class TrackedArrayList<T> extends ArrayList<T>
{
	private int trackedSize;
	
	public boolean updated()
	{
		int prevTrackedSize = this.trackedSize;
		this.trackedSize = this.size();
		return !(prevTrackedSize == this.trackedSize);
	}
}