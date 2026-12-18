package dev.viboard.app.input;

import dev.viboard.app.profile.SendSettings;
import dev.viboard.app.hid.HidUsage;

public final class DraftSafetyProbe {
    public static void main(String[] args) {
        DraftSendState state = DraftSendState.from("a\r\nb\rc\td", SendSettings.defaults());
        assert state.text().equals("a\nb\nc\td") && state.hasControlKeys();
        assert new TextTyper().keystrokesFor(state.text()).stream()
                .filter(key -> key.usage() == HidUsage.KEY_ENTER).count() == 2;
        assert !DraftSendState.from("/plan", SendSettings.defaults()).hasControlKeys();
        DraftSession<String> session = new DraftSession<>();
        session.connect("A");
        session.edited(false);
        long revision = session.revision();
        session.connect(null);
        session.connect(new String("A"));
        assert !session.changedTarget() && session.revision() != revision;
        session.connect("B");
        session.edited(false);
        assert session.changedTarget();
        session.edited(true);
        session.edited(false);
        assert !session.changedTarget();
        session.connect(null);
        session.edited(true);
        session.edited(false);
        session.connect("B");
        assert session.changedTarget();
        System.out.println("DraftSafetyProbe passed");
    }
}
