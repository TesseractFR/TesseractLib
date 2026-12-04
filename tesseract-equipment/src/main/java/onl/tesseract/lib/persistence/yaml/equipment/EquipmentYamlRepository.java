package onl.tesseract.lib.persistence.yaml.equipment;

import onl.tesseract.lib.equipment.Equipment;
import onl.tesseract.lib.equipment.EquipmentRepository;
import onl.tesseract.lib.equipment.Invocable;
import onl.tesseract.lib.persistence.yaml.YamlSerializer;
import onl.tesseract.lib.repository.RepositoryWithCache;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.UUID;

public final class EquipmentYamlRepository extends RepositoryWithCache<Equipment, UUID> implements EquipmentRepository {

    public static final EquipmentYamlRepository INSTANCE = new EquipmentYamlRepository();

    private EquipmentYamlRepository() {
    }

    @Override
    public UUID idOf(Equipment entity) {
        return entity.getPlayerUUID();
    }

    @Override
    public @Nullable Equipment read(UUID id) {
        return EquipmentYamlSerializer.INSTANCE.loadFromFile(fileFor(id));
    }

    @Override
    public Equipment write(Equipment entity) {
        EquipmentYamlSerializer.INSTANCE.saveToFile(entity, fileFor(entity.getPlayerUUID()));
        return entity;
    }

    public <T extends Invocable> void registerTypeSerializer(String type, YamlSerializer<T> serializer) {
        InvocableYamlSerializer.INSTANCE.registerTypeSerializer(type, serializer);
    }

    private static File fileFor(UUID playerUUID) {
        return new File("plugins/Tesseract/players/" + playerUUID + "/equipment.yml");
    }
}
