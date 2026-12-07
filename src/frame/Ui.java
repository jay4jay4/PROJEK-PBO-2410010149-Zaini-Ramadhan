package frame;

import java.awt.*;
import javax.swing.*;

/** Helper kecil untuk menyusun form (label + input) pada GridBagLayout. */
class Ui {

    static void baris(JPanel panel, int row, String label, JComponent input) {
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 6, 4, 6);
        c.gridy = row;

        c.gridx = 0;
        c.anchor = GridBagConstraints.NORTHWEST;
        panel.add(new JLabel(label), c);

        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        panel.add(input, c);
    }

    static JPanel panelTombol(JButton... tombol) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        for (JButton b : tombol) {
            p.add(b);
        }
        return p;
    }

    static void lookAndFeelNimbus() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            // pakai tampilan default
        }
    }
}
