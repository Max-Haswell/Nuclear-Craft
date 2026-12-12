package nc.core;

import java.util.Map;

import cpw.mods.fml.relauncher.IFMLLoadingPlugin;

/** Early hook for the two metadata labels in Forge's 1.7.10 mod list. */
@IFMLLoadingPlugin.Name("NuclearCraft Mod List Labels")
@IFMLLoadingPlugin.MCVersion("1.7.10")
@IFMLLoadingPlugin.SortingIndex(999)
@IFMLLoadingPlugin.TransformerExclusions({"nc.core"})
public final class ModListMetadataCorePlugin implements IFMLLoadingPlugin {

	@Override
	public String[] getASMTransformerClass() {
		return new String[] {ModListMetadataTransformer.class.getName()};
	}

	@Override
	public String getModContainerClass() {
		return null;
	}

	@Override
	public String getSetupClass() {
		return null;
	}

	@Override
	public void injectData(Map<String, Object> data) {
	}

	@Override
	public String getAccessTransformerClass() {
		return null;
	}
}
