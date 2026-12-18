# Flexible layout roadmap

Viboard currently uses a fixed four-row deck. Users can change the actions assigned to keys while their positions remain fixed.

Future layout work may include moving the command pads, draft panel, trackball and keyboard independently. It may also allow moving keys and replacing slots within a row.

A layout editor will need a shared model for drawing controls, handling taps and sending HID reports. Changes should survive restarts and preserve existing assignments. Test both the editor and the resulting controls on phones with different screen sizes before releasing this feature.
