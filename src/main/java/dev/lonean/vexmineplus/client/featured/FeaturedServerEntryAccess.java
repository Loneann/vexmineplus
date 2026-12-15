package dev.lonean.vexmineplus.client.featured;

public interface FeaturedServerEntryAccess {
    FeaturedServerRowRegistry.Row vexmineplus$featuredRow();
    void vexmineplus$setFeaturedRow(FeaturedServerRowRegistry.Row row);
}
