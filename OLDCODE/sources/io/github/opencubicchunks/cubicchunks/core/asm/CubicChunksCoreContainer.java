package io.github.opencubicchunks.cubicchunks.core.asm;

import com.google.common.eventbus.EventBus;
import io.github.opencubicchunks.cubicchunks.core.CubicChunks;
import java.util.Collections;
import java.util.List;
import net.minecraftforge.fml.common.DummyModContainer;
import net.minecraftforge.fml.common.LoadController;
import net.minecraftforge.fml.common.ModMetadata;
import net.minecraftforge.fml.common.versioning.ArtifactVersion;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/* JADX INFO: loaded from: CubicChunks-1.12.2-0.0.1301.0-SNAPSHOT-all.jar:io/github/opencubicchunks/cubicchunks/core/asm/CubicChunksCoreContainer.class */
public class CubicChunksCoreContainer extends DummyModContainer {
    public static Logger LOGGER = LogManager.getLogger("CubicChunkcCore");

    public CubicChunksCoreContainer() {
        super(new ModMetadata());
        ModMetadata meta = getMetadata();
        meta.modId = "cubicchunkscore";
        meta.name = "Cubic Chunks Coremod";
        meta.version = getClass().getPackage().getImplementationVersion();
        if (meta.version == null) {
            LOGGER.error("No implementation version! If this is dev environment, this is normal");
            meta.version = "9999.9999.9999.9";
        }
        meta.logoFile = "/assets/cubicchunks/logo.png";
        meta.parent = CubicChunks.MODID;
    }

    public List<ArtifactVersion> getDependencies() {
        return Collections.emptyList();
    }

    public boolean registerBus(EventBus bus, LoadController controller) {
        return true;
    }
}
