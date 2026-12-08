package wbs.utils.util.configuration.conditions.comparisons;

import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.Nullable;
import wbs.utils.util.plugin.WbsAbstractSettings;
import wbs.utils.util.plugin.WbsSettings;

public class GreaterOrEqualComparison extends NumberComparison {
    public GreaterOrEqualComparison(ConfigurationSection parent, String key, @Nullable WbsAbstractSettings settings, @Nullable String directory) {
        super(parent, key, settings, directory);
    }

    @Override
    protected boolean compareNumbers(Number number, Number comparisonNumber) {
        return number.doubleValue() >= comparisonNumber.doubleValue();
    }
}
