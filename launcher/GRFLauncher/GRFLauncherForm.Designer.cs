namespace GRFLauncher
{
    partial class GRFLauncherForm
    {
        /// <summary>
        ///  Required designer variable.
        /// </summary>
        private System.ComponentModel.IContainer components = null;

        /// <summary>
        ///  Clean up any resources being used.
        /// </summary>
        /// <param name="disposing">true if managed resources should be disposed; otherwise, false.</param>
        protected override void Dispose(bool disposing)
        {
            if (disposing && (components != null))
            {
                components.Dispose();
            }
            base.Dispose(disposing);
        }

        #region Windows Form Designer generated code

        /// <summary>
        ///  Required method for Designer support - do not modify
        ///  the contents of this method with the code editor.
        /// </summary>
        private void InitializeComponent()
        {
            GRFLabel = new Label();
            CapabilityTestButton = new Button();
            LaunchGameButton = new Button();
            OpenGLCapatibilityLabel = new Label();
            SuspendLayout();
            // 
            // GRFLabel
            // 
            GRFLabel.AutoSize = true;
            GRFLabel.Font = new Font("Century Schoolbook", 19.8000011F, FontStyle.Italic, GraphicsUnit.Point, 0);
            GRFLabel.Location = new Point(233, 9);
            GRFLabel.Name = "GRFLabel";
            GRFLabel.Size = new Size(314, 40);
            GRFLabel.TabIndex = 0;
            GRFLabel.Text = "Green Ridge Forest";
            // 
            // CapabilityTestButton
            // 
            CapabilityTestButton.Font = new Font("Segoe UI", 12F, FontStyle.Regular, GraphicsUnit.Point, 0);
            CapabilityTestButton.Location = new Point(259, 83);
            CapabilityTestButton.Name = "CapabilityTestButton";
            CapabilityTestButton.Size = new Size(268, 41);
            CapabilityTestButton.TabIndex = 1;
            CapabilityTestButton.Text = "Perform Compatibility Test";
            CapabilityTestButton.UseVisualStyleBackColor = true;
            CapabilityTestButton.Click += CapabilityTestButton_Click_1;
            // 
            // LaunchGameButton
            // 
            LaunchGameButton.Enabled = false;
            LaunchGameButton.Font = new Font("Segoe UI", 10.2F, FontStyle.Regular, GraphicsUnit.Point, 0);
            LaunchGameButton.Location = new Point(259, 130);
            LaunchGameButton.Name = "LaunchGameButton";
            LaunchGameButton.Size = new Size(268, 29);
            LaunchGameButton.TabIndex = 2;
            LaunchGameButton.Text = "Launch Game";
            LaunchGameButton.UseVisualStyleBackColor = true;
            LaunchGameButton.Click += this.LaunchGameButton_Click;
            // 
            // OpenGLCapatibilityLabel
            // 
            OpenGLCapatibilityLabel.AutoSize = true;
            OpenGLCapatibilityLabel.Location = new Point(259, 188);
            OpenGLCapatibilityLabel.Name = "OpenGLCapatibilityLabel";
            OpenGLCapatibilityLabel.Size = new Size(0, 20);
            OpenGLCapatibilityLabel.TabIndex = 3;
            OpenGLCapatibilityLabel.TextAlign = ContentAlignment.MiddleCenter;
            // 
            // GRFLauncherForm
            // 
            AutoScaleDimensions = new SizeF(8F, 20F);
            AutoScaleMode = AutoScaleMode.Font;
            ClientSize = new Size(803, 235);
            Controls.Add(OpenGLCapatibilityLabel);
            Controls.Add(LaunchGameButton);
            Controls.Add(CapabilityTestButton);
            Controls.Add(GRFLabel);
            FormBorderStyle = FormBorderStyle.FixedDialog;
            MaximumSize = new Size(821, 282);
            Name = "GRFLauncherForm";
            Text = "Green Ridge Forest (Launcher)";
            Load += Form1_Load;
            ResumeLayout(false);
            PerformLayout();
        }

        #endregion

        private Label GRFLabel;
        private Button CapabilityTestButton;
        private Button LaunchGameButton;
        private Label OpenGLCapatibilityLabel;
    }
}
