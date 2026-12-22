PRODUCT_PACKAGES += AuraRazerCamera AuraDaxUI AuradaxService aura_vendor.dolby.hardware.dms@1.0 aura_vendor.dolby.hardware.dms@1.0-impl aura_libdlbdsservice aura_libaura_dax28_foundation aura_libdapparamstorage aura_libswdap aura_vendor.dolby.hardware.dms@1.0-service
PRODUCT_COPY_FILES += device/razer/aura/local-oem/blobs/vendor/etc/dolby/dax-default.xml:vendor/etc/dolby/dax-default.xml
PRODUCT_COPY_FILES += device/razer/aura/local-oem/blobs/vendor/etc/init/vendor.dolby.hardware.dms@1.0-service.rc:vendor/etc/init/vendor.dolby.hardware.dms@1.0-service.rc
PRODUCT_COPY_FILES += device/razer/aura/local-oem/blobs/system/system/etc/permissions/com.dolby.daxservice.xml:system/etc/permissions/com.dolby.daxservice.xml

PRODUCT_COPY_FILES += device/razer/aura/local-oem/aura-dax-compat.xml:system/etc/sysconfig/aura-dax-compat.xml

# Aura 4.9 supports CTS, not vold's pre-R adoptable filename default HEH.
# Keep the existing content mode, metadata encryption, policy version and /data.
PRODUCT_SYSTEM_PROPERTIES += ro.crypto.volume.filenames_mode=aes-256-cts
