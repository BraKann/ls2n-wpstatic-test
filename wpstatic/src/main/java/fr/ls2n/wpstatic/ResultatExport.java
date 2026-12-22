package fr.ls2n.wpstatic;

import java.time.Duration;

/**
 * ResultatExport
 */
public record ResultatExport(Site site, Boolean succes, Duration duree) {
}