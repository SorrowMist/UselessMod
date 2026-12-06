package com.sorrowmist.useless.client.gui;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.google.gson.Gson;
import com.sorrowmist.useless.core.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import java.util.*;

/** Forge 1.20.1 config editor: validates the whole visible page before applying anything. */
public final class PortConfigScreen extends Screen {
    private static final Gson JSON = new Gson();
    private final Screen parent;
    private ForgeConfigSpec spec = ConfigManager.COMMON_SPEC;
    private final List<ForgeConfigSpec.ConfigValue<?>> values = new ArrayList<>();
    private final Map<ForgeConfigSpec.ConfigValue<?>, EditBox> editors = new LinkedHashMap<>();
    private int page;
    private boolean singleSpec;
    private Component message = Component.empty();
    public PortConfigScreen(Screen parent) { super(text("title")); this.parent = parent; }
    public PortConfigScreen(Screen parent, ForgeConfigSpec selected, Component title) {
        super(title); this.parent=parent; this.spec=selected; this.singleSpec=true;
    }
    private void collect(UnmodifiableConfig config) {
        for (Object value : config.valueMap().values()) {
            if (value instanceof ForgeConfigSpec.ConfigValue<?> entry) values.add(entry);
            else if (value instanceof UnmodifiableConfig nested) collect(nested);
        }
    }
    private void select(ForgeConfigSpec selected) { spec=selected; page=0; message=Component.empty(); rebuildWidgets(); }
    private int rows() { return Math.max(1, (height-135)/40); }
    @Override protected void init() {
        values.clear(); editors.clear();
        if (spec.isLoaded()) collect(spec.getValues());
        values.sort(Comparator.comparing(value -> String.join(".",value.getPath())));
        if (!singleSpec) {
        addRenderableWidget(Button.builder(text("common"),b->select(ConfigManager.COMMON_SPEC)).bounds(width/2-155,25,100,20).build());
        addRenderableWidget(Button.builder(text("client"),b->select(ConfigManager.CLIENT_SPEC)).bounds(width/2-50,25,100,20).build());
        Button server=Button.builder(text("server"),b->select(ConfigManager.SERVER_SPEC)).bounds(width/2+55,25,100,20).build();
        server.active=minecraft.hasSingleplayerServer() && ConfigManager.SERVER_SPEC.isLoaded(); addRenderableWidget(server);
        }
        page=Math.min(page,Math.max(0,(values.size()-1)/rows()));
        int start=page*rows();
        for(int i=start;i<Math.min(values.size(),start+rows());i++) {
            var value = values.get(i);
            int y = 60 + (i - start) * 40;
            ForgeConfigSpec.ValueSpec rule = spec.getSpec().get(value.getPath());
            String path = String.join(".", value.getPath());
            String key = rule.getTranslationKey();
            Component label = key == null ? Component.literal(path) : Component.translatableWithFallback(key, path);
            EditBox box = new EditBox(font, 15, y + 13, width - 30, 20, label);
            box.setMaxLength(32767); Object current=value.get();
            box.setValue(current instanceof List<?> ? JSON.toJson(current) : String.valueOf(current));
            Component hint = tooltip(key, rule.getComment());
            if (hint != null) box.setTooltip(Tooltip.create(hint));
            editors.put(value,box); addRenderableWidget(box);
        }
        addRenderableWidget(Button.builder(text("previous"),b->{page--;rebuildWidgets();}).bounds(15,height-60,75,20).build()).active=page>0;
        addRenderableWidget(Button.builder(text("next"),b->{page++;rebuildWidgets();}).bounds(95,height-60,75,20).build()).active=(page+1)*rows()<values.size();
        addRenderableWidget(Button.builder(text("save"),b->save()).bounds(width-175,height-60,75,20).build()).active=spec.isLoaded();
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),b->onClose()).bounds(width-95,height-60,80,20).build());
        if(!spec.isLoaded()) message=text("not_loaded");
    }
    private static Component text(String key, Object... args) {
        return Component.translatable("gui.useless_mod.forge_config." + key, args);
    }

    private static Component tooltip(String key, String comment) {
        if (key != null) {
            Language language = Language.getInstance();
            if (language.has(key + ".tooltip")) return Component.translatable(key + ".tooltip");
            if (language.has(key + ".comment")) return Component.translatable(key + ".comment");
        }
        return comment == null ? null : Component.literal(comment);
    }

    private Object parse(Object original,String text) {
        if(original instanceof Boolean) { if(!text.equalsIgnoreCase("true")&&!text.equalsIgnoreCase("false")) throw new IllegalArgumentException(text("invalid_boolean").getString()); return Boolean.parseBoolean(text); }
        if(original instanceof Integer) return Integer.valueOf(text);
        if(original instanceof Long) return Long.valueOf(text);
        if(original instanceof Double) return Double.valueOf(text);
        if(original instanceof Float) return Float.valueOf(text);
        if(original instanceof Enum<?> item) return Arrays.stream(item.getDeclaringClass().getEnumConstants()).filter(e->((Enum<?>)e).name().equalsIgnoreCase(text)).findFirst().orElseThrow();
        if(original instanceof List<?>) return JSON.fromJson(text,List.class);
        return text;
    }
    @SuppressWarnings({"rawtypes","unchecked"}) private void save() {
        Map<ForgeConfigSpec.ConfigValue<?>,Object> pending=new LinkedHashMap<>();
        try {
            for(var entry:editors.entrySet()) {
                var key=entry.getKey(); Object parsed=parse(key.get(),entry.getValue().getValue());
                ForgeConfigSpec.ValueSpec rule=spec.getSpec().get(key.getPath());
                if(!rule.test(parsed)) throw new IllegalArgumentException(entry.getValue().getMessage().getString());
                pending.put(key,parsed);
            }
            pending.forEach((key,value)->((ForgeConfigSpec.ConfigValue)key).set(value)); spec.save();
            message=text("saved");
        } catch(RuntimeException invalid) { message=text("save_failed", Objects.toString(invalid.getMessage(), text("invalid_value").getString())); }
    }
    @Override public void onClose(){minecraft.setScreen(parent);}
    @Override public void render(GuiGraphics graphics,int mouseX,int mouseY,float partialTick) {
        renderBackground(graphics); super.render(graphics,mouseX,mouseY,partialTick);
        graphics.drawCenteredString(font,title,width/2,8,0xFFFFFF);
        for (EditBox box : editors.values()) {
            String label = font.plainSubstrByWidth(box.getMessage().getString(), box.getWidth());
            graphics.drawString(font, label, box.getX(), box.getY() - 13, 0xFFFFFF);
        }
        graphics.drawString(font,font.plainSubstrByWidth(message.getString(),width-30),15,height-30,0xFFFF80);
    }
}
