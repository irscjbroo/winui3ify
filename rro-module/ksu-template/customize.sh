#!/system/bin/sh
# Strictly systemless KernelSU RRO installer (NO init.rc, NO post-fs-data /system edits)
# KernelSU Safe Mode disables this module automatically without touching /system.

SKIPUNZIP=0

ui_print "********************************************"
ui_print "  WinUI3ify Fluent RRO (Systemless Module)  "
ui_print "********************************************"

if [ "$API" -lt 34 ]; then
  abort "! Android 14+ (API 34+) is required. Detected API: $API"
fi

ui_print "- Detected Android API: $API"
ui_print "- Installing WinUI3ifyFrameworkOverlay.apk -> system/product/overlay/"
ui_print "- Installing WinUI3ifySystemUIOverlay.apk -> system/product/overlay/"

set_perm_recursive "$MODPATH/system/product/overlay" 0 0 0755 0644

ui_print "- Done! Reboot to activate RRO overlays."
ui_print "- Enable overlays anytime via: cmd overlay enable com.winui3ify.overlay.framework"
ui_print "                               cmd overlay enable com.winui3ify.overlay.systemui"
