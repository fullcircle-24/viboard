package dev.viboard.app;

import java.util.List;
import java.util.Set;

public final class PairingSelectionProbe {
    public static void main(String[] args) {
        Set<String> before = Set.of("old");
        for (List<String> order : List.of(List.of("old","new"), List.of("new","old"))) {
            assert "new".equals(HostDirectory.newHost(before, order, item -> true));
        }
        assert HostDirectory.newHost(before, List.of("old"), item -> true) == null;
        assert HostDirectory.newHost(before, List.of("old","B","C"), item -> true) == null;
        assert HostDirectory.newHost(before, List.of("old","headset"), item -> false) == null;
        assert "B".equals(HostDirectory.newHost(before, List.of("old","B","headset"),
                item -> !item.equals("headset")));
        System.out.println("PairingSelectionProbe passed");
    }
}
