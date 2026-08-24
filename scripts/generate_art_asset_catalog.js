#!/usr/bin/env node

const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..');
const ASSET_ROOTS = [
    path.join(ROOT, 'src/main/resources/assets/abyssalcraft'),
    path.join(ROOT, 'src/main/generated/assets/abyssalcraft'),
];
const ASSET_DIRECTORIES = ['textures', 'models', 'geo', 'animations', 'particles', 'font', 'shaders'];
const LANGUAGE_FILE = path.join(ASSET_ROOTS[0], 'lang/zh_cn.json');
const OUTPUT = path.join(ROOT, 'docs/validation/AC-ART-ASSET-CATALOG-zh_cn.csv');
const mode = process.argv[2] || '--write';

if (!['--check', '--write'].includes(mode) || process.argv.length > 3) {
    console.error('Usage: node scripts/generate_art_asset_catalog.js [--check|--write]');
    process.exit(2);
}

const TYPE_ORDER = new Map([
    ['纹理', 0],
    ['纹理动画元数据', 1],
    ['方块模型', 2],
    ['物品模型', 3],
    ['Geo 模型', 4],
    ['OBJ 模型', 5],
    ['材质定义', 6],
    ['动画', 7],
    ['粒子定义', 8],
    ['字体定义', 9],
    ['着色器配置', 10],
    ['顶点着色器', 11],
    ['片元着色器', 12],
]);

const SPECIAL_NAMES = new Map([
    ['animations/entity/empty.animation.json', '通用空动画'],
    ['particles/abyssal_fx.json', '深渊特效粒子'],
    ['particles/blue_flame.json', '蓝焰粒子'],
    ['particles/pe_stream.json', '潜能流粒子'],
    ['font/aklo.json', '阿克洛字体'],
    ['shaders/core/rendertype_line.json', '线条渲染着色器配置'],
    ['shaders/core/rendertype_line.vsh', '线条渲染顶点着色器'],
    ['shaders/core/rendertype_line.fsh', '线条渲染片元着色器'],
    ['geo/player/star_spawn_tentacles.geo.json', '星之眷族触手模型'],
    ['geo/effect/dread_tentacle.geo.json', '恐惧触手模型'],
    ['geo/armor/dreadium_samurai_inner.geo.json', '恐惧武士盔甲内层模型'],
    ['geo/armor/dreadium_samurai_outer.geo.json', '恐惧武士盔甲外层模型'],
    ['textures/font/aklo.png', '阿克洛字体图集'],
    ['textures/particle/abyssal_fx.png', '深渊特效粒子纹理'],
    ['textures/particle/blue_flame.png', '蓝焰粒子纹理'],
    ['textures/misc/coraliumblur.png', '珊瑚视界遮罩'],
]);

const OWNER_ALIASES = new Map([
    ['abyssal_zombie', 'abyssalzombie'],
    ['anti_abyssal_zombie', 'antiabyssalzombie'],
    ['anti_zombie', 'antizombie'],
    ['anti_creeper', 'anticreeper'],
    ['anti_skeleton', 'antiskeleton'],
    ['anti_spider', 'antispider'],
    ['anti_ghoul', 'antighoul'],
    ['anti_player', 'antiplayer'],
    ['anti_steve', 'antiplayer'],
    ['anti_cow', 'anticow'],
    ['anti_pig', 'antipig'],
    ['anti_chicken', 'antichicken'],
    ['anti_bat', 'antibat'],
    ['dread_spawn', 'dreadspawn'],
    ['greater_dread_spawn', 'greaterdreadspawn'],
    ['lesser_dreadbeast', 'lesserdreadbeast'],
    ['shadow_creature', 'shadowcreature'],
    ['shadow_monster', 'shadowmonster'],
    ['shadow_beast', 'shadowbeast'],
    ['skeletongoliath', 'gskeleton'],
    ['skeleton_goliath', 'gskeleton'],
    ['gatekeeperminion', 'jzaharminion'],
    ['spawn_of_chagaroth', 'chagarothspawn'],
    ['sacthoth', 'shadowboss'],
    ['dreadkatana', 'dreadium_katana'],
    ['katana', 'dreadium_katana'],
    ['staff', 'staff_of_the_gatekeeper'],
    ['odb', 'oblivion_deathbomb'],
    ['dead_tree', 'dead_tree_log'],
    ['statetransformer', 'state_transformer'],
    ['azathothstatue', 'decorative_azathoth_statue'],
    ['cthulhustatue', 'decorative_cthulhu_statue'],
    ['hasturstatue', 'decorative_hastur_statue'],
    ['jzaharstatue', 'decorative_jzahar_statue'],
    ['nyarlathotepstatue', 'decorative_nyarlathotep_statue'],
    ['shubniggurathstatue', 'decorative_shub_niggurath_statue'],
    ['yogsothothstatue', 'decorative_yog_sothoth_statue'],
    ['abyssalshoggoth', 'shoggoth'],
    ['dreadedshoggoth', 'shoggoth'],
    ['omotholshoggoth', 'shoggoth'],
    ['shadowshoggoth', 'shoggoth'],
]);

const TOKEN_NAMES = new Map(Object.entries({
    abyssal: '深渊', abyssalcraft: '深渊国度', wasteland: '荒原', wastelands: '荒原',
    dread: '恐惧', dreadlands: '恐惧之地', dark: '暗色', darklands: '暗黑之地',
    omothol: '奥穆索', coralium: '珊瑚', antimatter: '反物质', ethaxium: '魂素',
    abyssalnite: '渊素', dreadium: '恐惧素', refined: '精炼', plated: '镀层',
    stone: '石', cobblestone: '圆石', brick: '砖', bricks: '砖', sand: '沙', glass: '玻璃',
    grass: '草方块', dirt: '泥土', muck: '淤泥', wood: '木', oak: '橡木', log: '原木',
    leaves: '树叶', sapling: '树苗', door: '门', tree: '树木', block: '方块', ore: '矿石',
    overlay: '覆盖层', glow: '辉光', glowmask: '发光遮罩', eyes: '发光眼', base: '基础',
    layer: '层', layered: '分层', armor: '护甲', helmet: '头盔', chestplate: '胸甲', leggings: '护腿', boots: '靴子',
    leather: '皮革', chainmail: '锁链', fur: '毛层', entity: '实体', model: '模型',
    item: '物品', gui: '界面', container: '容器', texture: '纹理', font: '字体', particle: '粒子',
    crystal: '水晶', shard: '碎片', fragment: '碎屑', alloy: '合金', gas: '气体', metal: '金属',
    curse: '诅咒', glint: '闪光', spell: '法术', book: '书籍', fireball: '火球', arrow: '箭', corarrow: '珊瑚箭',
    energy: '能量', collector: '收集器', pedestal: '基座', relay: '中继器', depositioner: '沉积器',
    ritual: '仪式', altar: '祭坛', sacrificial: '献祭', research: '研究', table: '台',
    crystallizer: '结晶器', materializer: '物质化器', transmutator: '嬗变器', spellcraft: '法术制作',
    brewing: '酿造', stand: '台', pipe: '管道', custom: '自定义', cube: '立方体', deco: '装饰', tiered: '分级',
    necronomicon: '死灵之书', structure: '结构', structures: '结构', biome: '生物群系',
    sky: '天空', environment: '环境', portal: '传送门', anchor: '锚点', glyph: '符文', glyphs: '符文',
    cloth: '布面', parts: '部件', part: '部件', misc: '部件', cracks: '裂纹', sigil: '印记',
    face: '表面', faces: '表面', front: '正面', side: '侧面', top: '顶部', bottom: '底部',
    still: '静止', flow: '流动', active: '工作中', open: '开启', pressed: '按下', down: '按下',
    inner: '内角', outer: '外角', double: '双层', inventory: '物品栏', wall: '墙面', post: '立柱',
    tall: '高连接', tilted: '倾斜', snowed: '覆雪', pulling: '拉弓', trim: '饰边', composite: '合成层',
    statue: '雕像', tombstone: '墓碑', mural: '壁画', monolith: '巨石', shoggoth: '修格斯',
    ghoul: '食尸鬼', shadow: '暗影', demon: '恶魔', evil: '邪恶', anti: '反物质', depths: '深渊',
    dragon: '巨龙', remnant: '残存者', jzahar: '扎哈尔', chagaroth: '查伽洛斯', samurai: '武士',
    azathoth: '阿撒托斯', cthulhu: '克苏鲁', hastur: '哈斯塔', nyarlathotep: '奈亚拉托提普',
    shub: '莎布', niggurath: '尼古拉丝', shubniggurath: '莎布·尼古拉丝',
    yog: '犹格', sothoth: '索托斯', yogsothoth: '犹格·索托斯', blue: '蓝色', flame: '火焰',
    stream: '流束', line: '线条', render: '渲染', type: '类型', empty: '空', animation: '动画',
    shader: '着色器', core: '核心', aklo: '阿克洛', blank: '空白', mask: '遮罩', tracker: '追踪器',
    compass: '罗盘', tentacle: '触手', tentacles: '触手', black: '黑色', hole: '洞', powerstone: '能量石',
    legacy: '旧版', effect: '特效', boss: '首领', elite: '精英', normal: '普通', orange: '奥兰治',
    librarian: '图书管理员', priest: '祭司', blacksmith: '铁匠', butcher: '屠夫', banker: '银行家', master: '大师',
    jei: 'JEI', nei: 'NEI', pe: 'PE', test: '测试', range: '范围', power: '力量', duration: '持续时间',
    iron: '铁', gold: '金', diamond: '钻石', infused: '注能', liquified: '液化', pearlescent: '珍珠质',
    dreaded: '恐惧', renderer: '渲染器', generated: '生成', default: '默认',
}));

const VARIANT_TOKENS = new Set([
    'active', 'bottom', 'double', 'down', 'eyes', 'flow', 'front', 'glowmask', 'inner', 'inventory',
    'left', 'off', 'on', 'open', 'outer', 'overlay', 'pressed', 'right', 'side', 'snowed', 'still',
    'tall', 'tilted', 'top', 'wall', 'post', 'nei', 'jei', 'test',
]);

function walk(directory) {
    if (!fs.existsSync(directory)) return [];
    return fs.readdirSync(directory, { withFileTypes: true }).flatMap(entry => {
        const target = path.join(directory, entry.name);
        return entry.isDirectory() ? walk(target) : [target];
    });
}

function relative(file, root) {
    return path.relative(root, file).replaceAll('\\', '/');
}

function normalize(value) {
    return value.toLowerCase()
        .replace(/\.png\.mcmeta$|\.geo\.json$|\.animation\.json$|\.(?:png|json|obj|mtl|vsh|fsh)$/g, '')
        .replace(/[^a-z0-9]+/g, '_')
        .replace(/^_+|_+$/g, '');
}

function compact(value) {
    return normalize(value).replaceAll('_', '');
}

function cleanTranslation(value) {
    return String(value).replace(/%(?:\d+\$)?[sdif]/g, '通用').replace(/\s+/g, ' ').trim();
}

const language = JSON.parse(fs.readFileSync(LANGUAGE_FILE, 'utf8').replace(/^\uFEFF/, ''));
const translatedOwners = [];
for (const [key, value] of Object.entries(language)) {
    const match = key.match(/^(block|item|entity|effect|fluid|container|dimension|jei)\.abyssalcraft\.(.+)$/)
        || key.match(/^(gui)\.abyssalcraft\.(.+)$/);
    if (!match || typeof value !== 'string') continue;
    translatedOwners.push({
        domain: match[1],
        id: normalize(match[2]),
        compact: compact(match[2]),
        name: cleanTranslation(value),
    });
}

function classify(relativePath) {
    if (relativePath.startsWith('textures/') && relativePath.endsWith('.png')) return '纹理';
    if (relativePath.startsWith('textures/') && relativePath.endsWith('.png.mcmeta')) return '纹理动画元数据';
    if (relativePath.startsWith('models/block/') && relativePath.endsWith('.json')) return '方块模型';
    if (relativePath.startsWith('models/item/') && relativePath.endsWith('.json')) return '物品模型';
    if (relativePath.endsWith('.geo.json')) return 'Geo 模型';
    if (relativePath.endsWith('.obj')) return 'OBJ 模型';
    if (relativePath.endsWith('.mtl')) return '材质定义';
    if (relativePath.startsWith('animations/') && relativePath.endsWith('.json')) return '动画';
    if (relativePath.startsWith('particles/') && relativePath.endsWith('.json')) return '粒子定义';
    if (relativePath.startsWith('font/') && relativePath.endsWith('.json')) return '字体定义';
    if (relativePath.startsWith('shaders/') && relativePath.endsWith('.json')) return '着色器配置';
    if (relativePath.startsWith('shaders/') && relativePath.endsWith('.vsh')) return '顶点着色器';
    if (relativePath.startsWith('shaders/') && relativePath.endsWith('.fsh')) return '片元着色器';
    throw new Error(`Unknown art asset type: ${relativePath}`);
}

function preferredDomains(relativePath, type) {
    if (type === '物品模型' || relativePath.startsWith('textures/item/')) return ['item', 'block', 'entity'];
    if (type === '方块模型' || relativePath.startsWith('textures/block/')) return ['block', 'item', 'entity'];
    if (relativePath.startsWith('geo/entity/') || relativePath.startsWith('textures/model/')) {
        return ['entity', 'item', 'block'];
    }
    if (relativePath.startsWith('geo/armor/') || relativePath.includes('/armor/')) return ['item', 'entity', 'block'];
    if (relativePath.startsWith('textures/gui/')) return ['container', 'gui', 'jei', 'entity', 'block', 'item', 'dimension'];
    if (relativePath.startsWith('textures/environment/')) return ['dimension', 'block'];
    return ['block', 'item', 'entity', 'effect', 'fluid', 'container', 'gui', 'jei', 'dimension'];
}

function candidateIds(relativePath) {
    const withoutExtension = normalize(relativePath);
    const segments = withoutExtension.split('_').filter(Boolean);
    const basename = normalize(path.basename(relativePath));
    const directorySegments = relativePath.split('/').slice(1, -1).map(normalize).filter(Boolean);
    const candidates = new Set([basename, ...directorySegments]);
    if (directorySegments.length) candidates.add(`${directorySegments.at(-1)}_${basename}`);
    if (directorySegments.length > 1) candidates.add(`${directorySegments.at(-2)}_${directorySegments.at(-1)}_${basename}`);
    candidates.add(withoutExtension);

    const variantParts = basename.split('_');
    while (variantParts.length > 1) {
        const last = variantParts.at(-1);
        if (!VARIANT_TOKENS.has(last) && !/^\d+$/.test(last)) break;
        variantParts.pop();
        candidates.add(variantParts.join('_'));
    }

    for (const candidate of [...candidates]) {
        const alias = OWNER_ALIASES.get(candidate) || OWNER_ALIASES.get(compact(candidate));
        if (alias) candidates.add(normalize(alias));
    }
    return [...candidates].filter(Boolean);
}

function findOwner(relativePath, type) {
    const candidates = candidateIds(relativePath);
    const preferences = preferredDomains(relativePath, type);
    let best = null;
    for (const owner of translatedOwners) {
        const domainIndex = preferences.indexOf(owner.domain);
        if (domainIndex < 0) continue;
        let relation = 0;
        for (const candidate of candidates) {
            if (candidate === owner.id) relation = Math.max(relation, 10000);
            else if (compact(candidate) === owner.compact) relation = Math.max(relation, 9800);
            else if (candidate.startsWith(`${owner.id}_`)) relation = Math.max(relation, 8000);
            else if (compact(candidate).startsWith(owner.compact) && owner.compact.length >= 5) {
                relation = Math.max(relation, 7000);
            }
        }
        if (!relation) continue;
        const score = relation + owner.id.length * 10 + (preferences.length - domainIndex) * 100;
        if (!best || score > best.score) best = { ...owner, score };
    }
    return best;
}

function humanize(value) {
    const tokens = normalize(value).split('_').filter(Boolean);
    if (!tokens.length) return '通用';
    return tokens.map(token => {
        if (/^\d+$/.test(token)) return `#${token}`;
        return TOKEN_NAMES.get(token) || token.toUpperCase();
    }).join('');
}

function variantDescription(relativePath) {
    const base = normalize(path.basename(relativePath));
    const descriptions = [];
    const add = value => {
        if (value && !descriptions.includes(value)) descriptions.push(value);
    };
    if (/_front(?:_|$)/.test(base)) add('正面');
    if (/_side(?:_|$)/.test(base)) add('侧面');
    if (/_top(?:_|$)/.test(base)) add('顶部');
    if (/_bottom(?:_|$)/.test(base)) add('底部');
    if (/_active(?:_|$)/.test(base)) add('工作中');
    if (/_eyes(?:_|$)/.test(base)) add('发光眼');
    if (/_glowmask(?:_|$)/.test(base)) add('发光遮罩');
    if (/_overlay(?:_|$)/.test(base)) add('覆盖层');
    if (/_inner(?:_|$)/.test(base)) add('内角');
    if (/_outer(?:_|$)/.test(base)) add('外角');
    if (/_tilted(?:_|$)/.test(base)) add('倾斜');
    if (/_open(?:_|$)/.test(base)) add('开启');
    if (/_pressed(?:_|$)|_down(?:_|$)/.test(base)) add('按下');
    if (/_inventory(?:_|$)/.test(base)) add('物品栏');
    if (/_still(?:_|$)/.test(base)) add('静止');
    if (/_flow(?:_|$)/.test(base)) add('流动');
    if (/_snowed(?:_|$)/.test(base)) add('覆雪');
    if (/_double(?:_|$)/.test(base)) add('双层');
    const layer = base.match(/_layer_(\d+)(?:_|$)/);
    if (layer) add(`第 ${layer[1]} 层`);
    const pulling = base.match(/_pulling_(\d+)(?:_|$)/);
    if (pulling) add(`拉弓阶段 ${pulling[1]}`);
    return descriptions.length ? `（${descriptions.join('、')}）` : '';
}

function fallbackName(relativePath, type) {
    const base = path.basename(relativePath).replace(/\.png\.mcmeta$|\.geo\.json$|\.animation\.json$|\.[^.]+$/g, '');
    if (relativePath.startsWith('textures/gui/necronomicon/')) return `死灵之书插图（${humanize(base)}）`;
    if (relativePath.startsWith('textures/gui/container/')) return `${humanize(base)}界面`;
    if (relativePath.startsWith('textures/gui/')) return `${humanize(base)}界面素材`;
    if (relativePath.startsWith('textures/environment/')) return `${humanize(base)}天空纹理`;
    if (relativePath.startsWith('textures/armor/')) {
        const family = relativePath.split('/')[2];
        return `${humanize(family)}护甲${humanize(base)}纹理`;
    }
    if (relativePath.startsWith('textures/models/armor/')) return `${humanize(base)}护甲纹理`;
    if (relativePath.startsWith('textures/model/')) return `${humanize(base)}实体纹理`;
    if (relativePath.startsWith('textures/block/')) return `${humanize(base)}方块纹理`;
    if (relativePath.startsWith('textures/item/')) return `${humanize(base)}物品纹理`;
    if (type === '方块模型') return `${humanize(base)}方块模型`;
    if (type === '物品模型') return `${humanize(base)}物品模型`;
    if (type === 'Geo 模型' || type === 'OBJ 模型') return `${humanize(base)}模型`;
    if (type === '材质定义') return `${humanize(base)}材质`;
    return `${humanize(base)}${type}`;
}

function chineseName(relativePath, type) {
    if (SPECIAL_NAMES.has(relativePath)) return { name: SPECIAL_NAMES.get(relativePath), source: 'special' };
    if (type === '纹理动画元数据') {
        const texturePath = relativePath.slice(0, -'.mcmeta'.length);
        const textureName = chineseName(texturePath, '纹理');
        return { name: `${textureName.name}动画元数据`, source: textureName.source };
    }
    const owner = findOwner(relativePath, type);
    if (owner) return { name: `${owner.name}${variantDescription(relativePath)}`, source: 'translation' };
    return { name: fallbackName(relativePath, type), source: 'inferred' };
}

const files = [];
for (const root of ASSET_ROOTS) {
    for (const directory of ASSET_DIRECTORIES) {
        for (const file of walk(path.join(root, directory))) {
            files.push({ file, root, relativePath: relative(file, root) });
        }
    }
}

const rows = files.map(({ relativePath }) => {
    const type = classify(relativePath);
    const localized = chineseName(relativePath, type);
    return {
        id: `abyssalcraft:${relativePath}`,
        name: localized.name,
        type,
        nameSource: localized.source,
    };
}).sort((left, right) => {
    const typeDifference = TYPE_ORDER.get(left.type) - TYPE_ORDER.get(right.type);
    return typeDifference || left.id.localeCompare(right.id, 'en');
});

const ids = new Set();
for (const row of rows) {
    if (ids.has(row.id)) throw new Error(`Duplicate art asset id: ${row.id}`);
    ids.add(row.id);
    if (!row.name || !row.type) throw new Error(`Incomplete art asset row: ${row.id}`);
    if (!TYPE_ORDER.has(row.type)) throw new Error(`Unknown output type: ${row.type}`);
}

const allowedAbbreviations = new Set(['PE', 'JEI', 'NEI', 'OBJ']);
const inferredEnglish = rows.filter(row => row.nameSource === 'inferred').flatMap(row =>
    [...row.name.matchAll(/[A-Z]{2,}/g)]
        .map(match => match[0])
        .filter(token => !allowedAbbreviations.has(token))
        .map(token => `${row.id}:${token}`));
if (inferredEnglish.length) {
    throw new Error(`Inferred Chinese names contain untranslated tokens:\n${inferredEnglish.join('\n')}`);
}

function csvCell(value) {
    return `"${String(value).replaceAll('"', '""')}"`;
}

const csv = '\uFEFF' + [
    ['id', '中文名', '类型'],
    ...rows.map(row => [row.id, row.name, row.type]),
].map(row => row.map(csvCell).join(',')).join('\r\n') + '\r\n';

if (mode === '--write') {
    fs.mkdirSync(path.dirname(OUTPUT), { recursive: true });
    fs.writeFileSync(OUTPUT, csv, 'utf8');
} else if (!fs.existsSync(OUTPUT) || fs.readFileSync(OUTPUT, 'utf8') !== csv) {
    throw new Error(`Art asset catalog is stale; run with --write: ${relative(OUTPUT, ROOT)}`);
}

const typeCounts = Object.fromEntries([...TYPE_ORDER.keys()].map(type => [type, rows.filter(row => row.type === type).length]));
const sourceCounts = Object.fromEntries(['translation', 'special', 'inferred']
    .map(source => [source, rows.filter(row => row.nameSource === source).length]));
console.log(`RR_ART_ASSET_CATALOG_OK mode=${mode.slice(2)} rows=${rows.length}`
    + ` types=${JSON.stringify(typeCounts)} names=${JSON.stringify(sourceCounts)}`);