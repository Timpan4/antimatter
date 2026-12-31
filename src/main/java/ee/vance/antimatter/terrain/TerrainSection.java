package ee.vance.antimatter.terrain;

/** Duck interface on vanilla's RenderSection (mixin terrain.RenderSectionTerrainMixin). */
public interface TerrainSection {
    SectionData antimatter$terrain();

    void antimatter$terrain(SectionData d);

    long antimatter$compiledSeq();

    void antimatter$compiledSeq(long seq);
}
