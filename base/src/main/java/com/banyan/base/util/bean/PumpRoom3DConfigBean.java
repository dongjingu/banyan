package com.banyan.base.util.bean;

import java.util.List;
import java.util.Map;

/**
 * 泵房 3D 场景配置模型
 * 用于描述泵房的三维结构、设备布局和关联数据
 */
public class PumpRoom3DConfigBean {

    private String pumpRoomId;      // 泵房ID
    private String name;            // 泵房名称
    private String type;            // 泵房类型 (如: 二次供水, 排水泵站)
    private SceneSettings sceneSettings; // 场景全局设置
    private List<GroupConfig> groups;    // 逻辑分组 (用于快速筛选/聚焦)
    private List<EntityConfig> entities; // 具体设备实体列表
    private List<ConnectionConfig> connections; // 连接关系 (如管道流向)

    public String getPumpRoomId() { return pumpRoomId; }
    public void setPumpRoomId(String pumpRoomId) { this.pumpRoomId = pumpRoomId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public SceneSettings getSceneSettings() { return sceneSettings; }
    public void setSceneSettings(SceneSettings sceneSettings) { this.sceneSettings = sceneSettings; }

    public List<GroupConfig> getGroups() { return groups; }
    public void setGroups(List<GroupConfig> groups) { this.groups = groups; }

    public List<EntityConfig> getEntities() { return entities; }
    public void setEntities(List<EntityConfig> entities) { this.entities = entities; }

    public List<ConnectionConfig> getConnections() { return connections; }
    public void setConnections(List<ConnectionConfig> connections) { this.connections = connections; }

    // --- 内部类定义 ---

    public static class SceneSettings {
        private double[] initialCameraPosition; // 初始相机位置 [x, y, z]
        private double[] initialCameraTarget;   // 初始相机注视点 [x, y, z]
        private String skybox;                  // 天空盒/环境贴图资源

        public double[] getInitialCameraPosition() { return initialCameraPosition; }
        public void setInitialCameraPosition(double[] initialCameraPosition) { this.initialCameraPosition = initialCameraPosition; }
        public double[] getInitialCameraTarget() { return initialCameraTarget; }
        public void setInitialCameraTarget(double[] initialCameraTarget) { this.initialCameraTarget = initialCameraTarget; }
        public String getSkybox() { return skybox; }
        public void setSkybox(String skybox) { this.skybox = skybox; }
    }

    public static class GroupConfig {
        private String id;
        private String name;
        private String type; // 分组类型 (pump_group, electrical, monitor)

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }

    public static class EntityConfig {
        private String id;
        private String name;
        private String type;        // 实体类型 (pump, valve, camera, cabinet)
        private String groupId;     // 所属分组ID
        private String modelAsset;  // 3D模型资源路径或ID
        private Transform transform; // 空间变换信息
        private Map<String, String> dataPoints; // 关联数据点 { "status": "point_id_1", "pressure": "point_id_2" }
        private Map<String, Object> properties; // 其他自定义属性 (如: 视频流地址)

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
        public String getGroupId() { return groupId; }
        public void setGroupId(String groupId) { this.groupId = groupId; }
        public String getModelAsset() { return modelAsset; }
        public void setModelAsset(String modelAsset) { this.modelAsset = modelAsset; }
        public Transform getTransform() { return transform; }
        public void setTransform(Transform transform) { this.transform = transform; }
        public Map<String, String> getDataPoints() { return dataPoints; }
        public void setDataPoints(Map<String, String> dataPoints) { this.dataPoints = dataPoints; }
        public Map<String, Object> getProperties() { return properties; }
        public void setProperties(Map<String, Object> properties) { this.properties = properties; }
    }

    public static class Transform {
        private double[] position; // [x, y, z]
        private double[] rotation; // [x, y, z] (欧拉角)
        private double[] scale;    // [x, y, z]

        public double[] getPosition() { return position; }
        public void setPosition(double[] position) { this.position = position; }
        public double[] getRotation() { return rotation; }
        public void setRotation(double[] rotation) { this.rotation = rotation; }
        public double[] getScale() { return scale; }
        public void setScale(double[] scale) { this.scale = scale; }
    }

    public static class ConnectionConfig {
        private String fromEntityId;
        private String toEntityId;
        private String type; // 连接类型 (pipe_water, pipe_electric)

        public String getFromEntityId() { return fromEntityId; }
        public void setFromEntityId(String fromEntityId) { this.fromEntityId = fromEntityId; }
        public String getToEntityId() { return toEntityId; }
        public void setToEntityId(String toEntityId) { this.toEntityId = toEntityId; }
        public String getType() { return type; }
        public void setType(String type) { this.type = type; }
    }
}
