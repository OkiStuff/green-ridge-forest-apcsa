package prefabs.objects;

import assets.Images;
import engine.world.Face;
import engine.world.Prefab;
import utils.math.Vector2;

public class IndoorCabin extends Prefab
{

    @Override
    protected Face[] model()
    {
        return new Face[]
                {
                        new Face(new Vector2(5f, 5f), 14f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(5f, -5f), 14f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(12f, 0f), 10f, Face.Orientation.VERTICAL, Images.Textures.wood, null),
                        new Face(new Vector2(-2f, 0f), 2f, Face.Orientation.VERTICAL, Images.Textures.door, null),
                        new Face(new Vector2(-1.25f, -1f), 1.5f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(2f, -1f), 1.5f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(2.75f, -3f), 4f, Face.Orientation.VERTICAL, Images.Textures.wood, null),
                        new Face(new Vector2(-1.25f, 1f), 1.5f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(2f, 1f), 1.5f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(2.75f, 3f), 4f, Face.Orientation.VERTICAL, Images.Textures.wood, null),
                        new Face(new Vector2(11.25f, 1f), 1.5f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(8.15f, 1f), 1.5f, Face.Orientation.HORIZONTAL, Images.Textures.wood, null),
                        new Face(new Vector2(7.4f, 3f), 4f, Face.Orientation.VERTICAL, Images.Textures.wood, null),
                        new Face(new Vector2(-2f, 0f), 10f, Face.Orientation.VERTICAL, Images.Textures.wood, null)
                };
    }
}
