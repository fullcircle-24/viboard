/*
 * Copyright 2018 Google LLC All Rights Reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

// Adapted by Viboard from ginkage/wearmouse, bluetooth/Constants.java.
// Kept the keyboard and mouse collections, dropped the battery collection,
// renamed report IDs and moved SDP configuration out of this descriptor.
// See THIRD_PARTY_NOTICES.md and licenses/Apache-2.0.txt.

package dev.viboard.app.hid;

public final class HidDescriptor {
    public static final byte REPORT_ID_KEYBOARD = 1;
    public static final byte REPORT_ID_MOUSE = 2;

    public static final byte[] KEYBOARD_MOUSE_DESCRIPTOR = new byte[] {
            // Keyboard, report id 1, 8-byte boot-style report.
            (byte) 0x05, (byte) 0x01,
            (byte) 0x09, (byte) 0x06,
            (byte) 0xA1, (byte) 0x01,
            (byte) 0x85, REPORT_ID_KEYBOARD,
            (byte) 0x05, (byte) 0x07,
            (byte) 0x19, (byte) 0xE0,
            (byte) 0x29, (byte) 0xE7,
            (byte) 0x15, (byte) 0x00,
            (byte) 0x25, (byte) 0x01,
            (byte) 0x75, (byte) 0x01,
            (byte) 0x95, (byte) 0x08,
            (byte) 0x81, (byte) 0x02,
            (byte) 0x75, (byte) 0x08,
            (byte) 0x95, (byte) 0x01,
            (byte) 0x81, (byte) 0x01,
            (byte) 0x75, (byte) 0x08,
            (byte) 0x95, (byte) 0x06,
            (byte) 0x15, (byte) 0x00,
            (byte) 0x25, (byte) 0x65,
            (byte) 0x05, (byte) 0x07,
            (byte) 0x19, (byte) 0x00,
            (byte) 0x29, (byte) 0x65,
            (byte) 0x81, (byte) 0x00,
            (byte) 0xC0,

            // Mouse, report id 2: buttons, relative X/Y, wheel.
            (byte) 0x05, (byte) 0x01,
            (byte) 0x09, (byte) 0x02,
            (byte) 0xA1, (byte) 0x01,
            (byte) 0x85, REPORT_ID_MOUSE,
            (byte) 0x09, (byte) 0x01,
            (byte) 0xA1, (byte) 0x00,
            (byte) 0x05, (byte) 0x09,
            (byte) 0x19, (byte) 0x01,
            (byte) 0x29, (byte) 0x03,
            (byte) 0x15, (byte) 0x00,
            (byte) 0x25, (byte) 0x01,
            (byte) 0x75, (byte) 0x01,
            (byte) 0x95, (byte) 0x03,
            (byte) 0x81, (byte) 0x02,
            (byte) 0x75, (byte) 0x05,
            (byte) 0x95, (byte) 0x01,
            (byte) 0x81, (byte) 0x01,
            (byte) 0x05, (byte) 0x01,
            (byte) 0x09, (byte) 0x30,
            (byte) 0x09, (byte) 0x31,
            (byte) 0x09, (byte) 0x38,
            (byte) 0x15, (byte) 0x81,
            (byte) 0x25, (byte) 0x7F,
            (byte) 0x75, (byte) 0x08,
            (byte) 0x95, (byte) 0x03,
            (byte) 0x81, (byte) 0x06,
            (byte) 0xC0,
            (byte) 0xC0,
    };

    private HidDescriptor() {
    }
}
