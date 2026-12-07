import java.util.Scanner;

public class LineEncoding {

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter bit string: ");
        String bits = sc.next();
        int n = bits.length();

        // Every bit is split into 2 halves, so each scheme has 2n levels.
        // A level is +1 (+V), 0 (0V) or -1 (-V).
        int[] uni = new int[2 * n], polar = new int[2 * n], rz = new int[2 * n], nrzi = new int[2 * n];
        int[] ami = new int[2 * n], man = new int[2 * n], dman = new int[2 * n];

        int nrziLevel = -1;   // NRZ-I: line starts LOW
        int lastOne = -1;     // AMI: last pulse was -V, so the first 1 becomes +V
        int dmanEnd = -1;     // Diff Manchester: line was LOW before the first bit

        for (int i = 0; i < n; i++) {
            int h1 = 2 * i, h2 = 2 * i + 1;      // first half, second half of bit i
            boolean one = bits.charAt(i) == '1';

            // Unipolar NRZ: 1 = +V, 0 = 0V
            uni[h1] = uni[h2] = one ? 1 : 0;

            // Polar NRZ-L: 1 = +V, 0 = -V
            polar[h1] = polar[h2] = one ? 1 : -1;

            // Polar RZ: 1 = +V, 0 = -V for the first half, then return to 0V
            rz[h1] = one ? 1 : -1;
            rz[h2] = 0;

            // NRZ-I: 1 = invert the level, 0 = keep the level
            if (one) nrziLevel = -nrziLevel;
            nrzi[h1] = nrzi[h2] = nrziLevel;

            // Bipolar AMI: 0 = 0V, 1 = +V and -V alternately
            if (one) {
                lastOne = -lastOne;
                ami[h1] = ami[h2] = lastOne;
            }

            // Manchester (IEEE 802.3): 0 = high->low, 1 = low->high
            man[h1] = one ? -1 : 1;
            man[h2] = -man[h1];

            // Differential Manchester: 0 = transition at start, 1 = no transition at start
            // (there is ALWAYS a transition in the middle)
            dman[h1] = one ? dmanEnd : -dmanEnd;
            dman[h2] = -dman[h1];
            dmanEnd = dman[h2];
        }

        show("Unipolar NRZ", bits, uni);
        show("Polar NRZ-L", bits, polar);
        show("Polar RZ", bits, rz);
        show("NRZ-I", bits, nrzi);
        show("Bipolar AMI", bits, ami);
        show("Manchester", bits, man);
        show("Differential Manchester", bits, dman);
    }

    // Prints the level list and a 3-row ASCII waveform (+V, 0, -V) for one scheme
    static void show(String name, String bits, int[] lv) {
        System.out.println("\n" + name);

        // 1) Level of each bit, e.g. +V  or  +V/-V when it changes in the middle
        System.out.print("Levels :");
        for (int i = 0; i < bits.length(); i++) {
            String s = sym(lv[2 * i]);
            if (lv[2 * i + 1] != lv[2 * i]) s = s + "/" + sym(lv[2 * i + 1]);
            System.out.print(" " + s);
        }
        System.out.println();

        // 2) Waveform: bits on top, then one row per voltage level
        System.out.print("Bits   ");
        for (int i = 0; i < bits.length(); i++) System.out.print("   " + bits.charAt(i) + "  ");
        System.out.println();

        String[] label = {"+V     ", "0      ", "-V     "};
        for (int r = 0; r < 3; r++) {
            int row = 1 - r;                     // row value: +1, 0, -1
            System.out.print(label[r]);
            for (int k = 0; k < lv.length; k++) {
                int prev = (k == 0) ? lv[0] : lv[k - 1];
                // vertical edge '|' if the level jumps across this row
                boolean edge = prev != lv[k] && row <= Math.max(prev, lv[k]) && row >= Math.min(prev, lv[k]);
                System.out.print(edge ? "|" : " ");
                System.out.print(lv[k] == row ? "__" : "  ");
            }
            System.out.println();
        }
    }

    static String sym(int v) {
        return v == 1 ? "+V" : (v == 0 ? "0" : "-V");
    }
}
