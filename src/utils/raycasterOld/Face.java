package utils.raycasterOld;

import utils.raycasterOld.objects.Object3D;
import org.newdawn.slick.Color;
import org.newdawn.slick.Image;

public record Face(Object3D parent, Image image, double x, double y, double width, double length, double angle, Color color)
{
}