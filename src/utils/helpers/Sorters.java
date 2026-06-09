package utils.helpers;

import java.util.List;

public final class Sorters
{
	public interface BinarySortable
	{
		int key();
	}
	
	private static int binaryKey(BinarySortable sortable) throws IllegalStateException
	{
		if (sortable.key() != 0 && sortable.key() != 1)
		{
			throw new IllegalStateException("BinarySortable key must be either 0 or 1");
		}
		
		return sortable.key();
	}
	
	// Values that are 0 go to the left, values that are +1 go to the right
	public static <T extends BinarySortable> void binaryArraySort(T[] arr) throws IllegalStateException
	{
		int left = 0;
		int right = arr.length - 1;
		
		while (left < right)
		{
			while (binaryKey(arr[left]) == 0 && left < right)
			{
				left++;
			}
			
			while (binaryKey(arr[right]) == 1 && left < right)
			{
				right--;
			}
			
			if (left < right)
			{
				T swap = arr[left];
				arr[left] = arr[right];
				arr[right] = swap;
				left++;
				right--;
			}
		}
	}

	public static <T extends BinarySortable> void binaryArraySort(List<T> arr) throws IllegalStateException
	{
		int left = 0;
		int right = arr.size() - 1;

		while (left < right)
		{
			while (binaryKey(arr.get(left)) == 0 && left < right)
			{
				left++;
			}

			while (binaryKey(arr.get(right)) == 1 && left < right)
			{
				right--;
			}

			if (left < right)
			{
				T swap = arr.get(left);
				arr.set(left, arr.get(right));
				arr.set(right, swap);
				left++;
				right--;
			}
		}
	}
}