using Microsoft.UI.Xaml;
using Microsoft.UI.Xaml.Input;

namespace Picxy.Shell;

public sealed partial class MainWindow : Window
{
    public MainWindow()
    {
        InitializeComponent();
    }

    // Navigation is intentionally inert until the real Gecko content area is
    // integrated (Phase 0 PoC gate). No fake browser behaviour — SPEC §59.14.
    private void OnAddressKeyDown(object sender, KeyRoutedEventArgs e)
    {
        // placeholder for future Gecko navigation bridge
    }
}
