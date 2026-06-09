# Mathematical Explanation of Billboard Rendering

The billboard rendering algorithm can be broken down into several mathematical steps that transform 3D world coordinates into 2D screen coordinates with proper perspective scaling.

## 1. Vector from Camera to Billboard

We start by computing the displacement vector from the camera to the billboard:

$$\vec{d} = \vec{p}_{billboard} - \vec{p}_{camera}$$

Where $\vec{p}_{billboard}$ and $\vec{p}_{camera}$ are position vectors in world space.

## 2. Distance Calculation

The Euclidean distance is calculated as the magnitude of this vector:

$$distance = ||\vec{d}|| = \sqrt{d_x^2 + d_y^2}$$

## 3. Angle Calculation

The angle to the billboard in world space is:

$$\theta_{billboard} = \arctan2(d_y, d_x)$$

Where arctan2 is the two-argument arctangent function that handles all quadrants correctly.

## 4. Relative Angle Computation

The relative angle between the camera's forward direction and the billboard is:

$$\theta_{relative} = \theta_{billboard} - \theta_{camera}$$

This is then normalized to the range $[-180°, 180°]$ using:

$$\theta_{normalized} = ((\theta_{relative} + 180°) \bmod 360°) - 180°$$

## 5. Field of View Check

The billboard is in the field of view if:

$$|\theta_{normalized}| < \frac{FOV}{2}$$

## 6. Screen X-Coordinate Mapping

The horizontal screen position is determined by mapping the normalized angle to screen coordinates:

$$x_{screen} = \frac{width_{viewport}}{2} + \frac{\theta_{normalized}}{FOV} \times width_{viewport}$$

This creates a linear mapping where:
- The center of the screen corresponds to a relative angle of 0°
- The left edge corresponds to $-\frac{FOV}{2}$
- The right edge corresponds to $\frac{FOV}{2}$

## 7. Perspective Scaling

The perceived size of the billboard decreases with distance according to the perspective projection formula:

$$height_{screen} = \frac{height_{billboard} \times \frac{height_{viewport}}{2}}{distance}$$

$$width_{screen} = \frac{width_{billboard} \times \frac{width_{viewport}}{2}}{distance}$$

This is derived from the small-angle approximation in perspective projection, where:

$$size_{screen} \approx \frac{size_{world} \times focal\_length}{distance}$$

With $\frac{height_{viewport}}{2}$ serving as an approximation of the focal length.

## 8. Screen Y-Coordinate Calculation

The vertical position centers the billboard:

$$y_{screen} = \frac{height_{viewport}}{2} - \frac{height_{screen}}{2}$$

## 9. Color/Intensity Adjustment

The apparent brightness decreases with distance:

$$darkening\_factor = \frac{distance}{max\_distance}$$

$$color_{rendered} = color_{original} \times (1 - darkening\_factor)$$

This simulates atmospheric attenuation and provides additional depth cues.

The complete rendering process transforms 3D positions into 2D screen coordinates while maintaining proper perspective, occlusion, and visual cues that create the illusion of 3D space.