using OpenTK.Windowing.Desktop;
using OpenTK.Graphics.OpenGL4;
using System.Diagnostics;
using OpenTK.Windowing.GraphicsLibraryFramework;

namespace GRFLauncher
{
    public partial class GRFLauncherForm : Form
    {
        public GRFLauncherForm()
        {
            InitializeComponent();
        }

        private void Form1_Load(object sender, EventArgs e)
        {

        }

        private void CapabilityTestButton_Click_1(object sender, EventArgs e)
        {
            string version = TestOpenGLVersion(new Version(4, 6));

            var versionParts = version.Split(' ')[0].Split('.');
            int major = int.Parse(versionParts[0]);
            int minor = int.Parse(versionParts[1]);

            if (major > 4 || (major == 4 && minor >= 6))
            {
                OpenGLCapatibilityLabel.ForeColor = Color.Green;
                OpenGLCapatibilityLabel.Text = "Compatibility Test Passed! (" + version + ")";
            }

            else
            {
                string versionInfo = " (" + version + ")";
                
                if (major == 0)
                {
                    versionInfo = "";
                }

                OpenGLCapatibilityLabel.ForeColor = Color.Red;
                OpenGLCapatibilityLabel.Text = "OpenGL 4.6+ not supported, try updating your graphics drivers." + versionInfo;
                OpenGLCapatibilityLabel.Left -= 100;
            }

            LaunchGameButton.Enabled = true;
        }

        private string TestOpenGLVersion(Version version)
        {
            // Create dummy OpenGL context and test if GL 4.5 is supported

            var windowSettings = new NativeWindowSettings()
            {
                ClientSize = new OpenTK.Mathematics.Vector2i(1, 1),
                Title = "Dummy",
                StartVisible = false,

                APIVersion = version
            };

            try
            {
                using (var window = new GameWindow(GameWindowSettings.Default, windowSettings))
                {
                    return GL.GetString(StringName.Version);
                }
            }

            catch (GLFWException _)
            {
                if (version.Major == 5)
                {
                    return "0.0.0";
                }

                return TestOpenGLVersion(new Version(3,3));
            }
        }

        private void LaunchGameButton_Click(object sender, EventArgs e)
        {
            string launchBat = "launch.bat";

            ProcessStartInfo processStartInfo = new ProcessStartInfo()
            {
                FileName = launchBat,
                UseShellExecute = true,
                CreateNoWindow = false,
                Arguments = "1"
            };

            try
            {
                Process.Start(processStartInfo);
            }

            catch (Exception ex)
            {
                MessageBox.Show("Failed to start Green Ridge Forest: " + ex.Message);
            }

            this.Close();
        }
    }
}
