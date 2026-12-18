# Third-party notices

## WearMouse by ginkage

Copyright 2018 Google LLC All Rights Reserved.

The keyboard and mouse portions of the HID report descriptor in
[HidDescriptor.java](src/dev/viboard/app/hid/HidDescriptor.java) match
[WearMouse’s Constants.java](https://github.com/ginkage/wearmouse/blob/bc373a8aa258c6892dda46d3c90bf8355d591286/app/src/main/java/com/ginkage/wearmouse/bluetooth/Constants.java).
They are distributed under the [Apache License, Version 2.0](licenses/Apache-2.0.txt).

Viboard keeps the keyboard and mouse report IDs and layouts, omits the
battery collection, renames the constants and separates the descriptor
from Android SDP configuration. WearMouse also informed the separation
of HID registration, callbacks and report sending.

The Viboard source distribution and APK include this notice, the Apache
license and the [MIT license](LICENSE) for Viboard’s own work.
