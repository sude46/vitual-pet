/**
 * 宠物小屋 3D 场景（Three.js，本地引入，无需联网）
 * 用法：给容器加 class="pet-scene"，并设置 data-model / data-status / data-react / data-fallback
 */
(function () {
    'use strict';

    var SPECIES = {
        cat: {body: 0xf2a35c, belly: 0xffe9cf, ear: 'triangle', tail: 'long', muzzle: 0xfff1e0},
        dog: {body: 0xc9dcf6, belly: 0xf7fbff, ear: 'floppy', tail: 'stub', muzzle: 0xffffff},
        rabbit: {body: 0xffe0ea, belly: 0xfff5f8, ear: 'long', tail: 'fluffy', muzzle: 0xffffff},
        fox: {body: 0xf2793d, belly: 0xfff4ea, ear: 'triangle', tail: 'bushy', muzzle: 0xfff4ea},
        penguin: {body: 0x38445c, belly: 0xf4f7ff, ear: 'none', tail: 'none', beak: 0xf2a154, flipper: true},
        hamster: {body: 0xf2b95c, belly: 0xffe9c9, ear: 'tiny', tail: 'stub', cheeks: 0xffd9c0},
        corgi: {body: 0xf0954a, belly: 0xfff5ec, ear: 'triangle', tail: 'stub', shortLegs: true},
        panda: {body: 0xf7f9ff, belly: 0xffffff, ear: 'roundBlack', tail: 'stub', patches: true, blackLimbs: true},
        chinchilla: {body: 0xc9cfdd, belly: 0xeef1f8, ear: 'bigRound', tail: 'fluffy', muzzle: 0xf4f6fb}
    };

    function hasWebGL() {
        try {
            var canvas = document.createElement('canvas');
            return !!(window.WebGLRenderingContext &&
                (canvas.getContext('webgl') || canvas.getContext('experimental-webgl')));
        } catch (e) {
            return false;
        }
    }

    function fallback(el) {
        var url = el.getAttribute('data-fallback');
        if (url) {
            el.innerHTML = '<img class="scene-fallback" src="' + url + '" alt="宠物">';
        }
    }

    function mat(color, extra) {
        var options = {color: color, roughness: 0.72, metalness: 0.02};
        if (extra) {
            Object.keys(extra).forEach(function (k) { options[k] = extra[k]; });
        }
        return new THREE.MeshStandardMaterial(options);
    }

    function mesh(geometry, material, castShadow) {
        var m = new THREE.Mesh(geometry, material);
        if (castShadow !== false) {
            m.castShadow = true;
            m.receiveShadow = true;
        }
        return m;
    }

    /* ---------------- 房间 ---------------- */

    var ROOM_THEMES = {
        cream: {
            floor: 0xdec49e, wall: 0xead9c2, board: 0xfffdf7, sky: 0x9fd0ff,
            rug: 0xffb3c8, bed: 0xf29bb4, cushion: 0xfff4f7, frame: 0xffffff,
            art: 0xffd9e3, pot: 0xc98b52, leaf: 0x6fbb78, leaf2: 0x86ca8f
        },
        forest: {
            floor: 0xc9b691, wall: 0xe2ead5, board: 0xfdfcf4, sky: 0xbfe3c0,
            rug: 0xb9cdaa, bed: 0xa9c48f, cushion: 0xf6fbf0, frame: 0xfffdf7,
            art: 0xd8e6c8, pot: 0xa9713f, leaf: 0x5e9e66, leaf2: 0x7cb97f
        },
        night: {
            floor: 0x5c5163, wall: 0x4a4863, board: 0xe6dccb, sky: 0x22345c,
            rug: 0x8a7ba3, bed: 0xb08fb5, cushion: 0xe8dff2, frame: 0xe6dccb,
            art: 0x9c8fbf, pot: 0x8a5f46, leaf: 0x4e7f63, leaf2: 0x5f9273
        }
    };

    function buildRoom(showcase, theme) {
        var pal = ROOM_THEMES[theme] || ROOM_THEMES.cream;
        var room = new THREE.Group();
        var floor = mesh(new THREE.BoxGeometry(6, 0.2, 4.6), mat(pal.floor, {roughness: 0.95}), false);
        floor.position.y = -0.1;
        floor.receiveShadow = true;
        room.add(floor);

        var wall = mesh(new THREE.PlaneGeometry(6, 3), mat(pal.wall, {roughness: 1}), false);
        wall.position.set(0, 1.5, -2.3);
        wall.receiveShadow = true;
        room.add(wall);

        var board = mesh(new THREE.BoxGeometry(6, 0.1, 0.06), mat(pal.board), false);
        board.position.set(0, 0.05, -2.27);
        room.add(board);

        // 窗户
        var sky = mesh(new THREE.PlaneGeometry(1.15, 0.85), mat(pal.sky, {roughness: 1}), false);
        sky.position.set(-1.45, 1.72, -2.285);
        room.add(sky);
        var frameMat = mat(pal.frame);
        var frameH1 = mesh(new THREE.BoxGeometry(1.3, 0.07, 0.06), frameMat, false);
        frameH1.position.set(-1.45, 2.18, -2.27);
        var frameH2 = frameH1.clone();
        frameH2.position.y = 1.26;
        var frameV1 = mesh(new THREE.BoxGeometry(0.07, 1.0, 0.06), frameMat, false);
        frameV1.position.set(-2.03, 1.72, -2.27);
        var frameV2 = frameV1.clone();
        frameV2.position.x = -0.87;
        var cross = mesh(new THREE.BoxGeometry(0.05, 0.85, 0.05), frameMat, false);
        cross.position.set(-1.45, 1.72, -2.26);
        room.add(frameH1, frameH2, frameV1, frameV2, cross);

        // 挂画
        var frame = mesh(new THREE.BoxGeometry(0.8, 0.58, 0.05), mat(pal.frame), false);
        frame.position.set(1.35, 1.75, -2.26);
        var art = mesh(new THREE.PlaneGeometry(0.68, 0.46), mat(pal.art, {roughness: 1}), false);
        art.position.set(1.35, 1.75, -2.225);
        room.add(frame, art);

        // 地毯
        var rug = mesh(new THREE.CircleGeometry(1.22, 48), mat(pal.rug, {roughness: 1}), false);
        rug.rotation.x = -Math.PI / 2;
        rug.position.set(0.1, 0.011, 0.15);
        rug.receiveShadow = true;
        room.add(rug);

        // 宠物床
        var bedBase = mesh(new THREE.CylinderGeometry(0.56, 0.5, 0.18, 32), mat(pal.bed));
        bedBase.position.set(-1.72, 0.09, -1.12);
        var cushion = mesh(new THREE.CylinderGeometry(0.42, 0.42, 0.1, 32), mat(pal.cushion), false);
        cushion.position.set(-1.72, 0.18, -1.12);
        room.add(bedBase, cushion);

        // 食盆
        var bowl = mesh(new THREE.CylinderGeometry(0.24, 0.19, 0.14, 24), mat(0x7fa3ef));
        bowl.position.set(1.55, 0.07, 0.85);
        var food = mesh(new THREE.SphereGeometry(0.16, 16, 12), mat(0xffcf8a), false);
        food.position.set(1.55, 0.17, 0.85);
        food.scale.y = 0.55;
        room.add(bowl, food);

        // 绿植
        var pot = mesh(new THREE.CylinderGeometry(0.18, 0.14, 0.26, 20), mat(pal.pot));
        pot.position.set(1.95, 0.13, -1.62);
        var leaf1 = mesh(new THREE.SphereGeometry(0.28, 20, 16), mat(pal.leaf));
        leaf1.position.set(1.95, 0.52, -1.62);
        var leaf2 = mesh(new THREE.SphereGeometry(0.19, 16, 12), mat(pal.leaf2));
        leaf2.position.set(1.72, 0.64, -1.55);
        room.add(pot, leaf1, leaf2);

        if (theme === 'forest') {
            // 多一盆小植物和蘑菇
            var pot2 = mesh(new THREE.CylinderGeometry(0.12, 0.1, 0.18, 16), mat(pal.pot));
            pot2.position.set(-2.25, 0.09, 1.15);
            var leaf3 = mesh(new THREE.SphereGeometry(0.2, 16, 12), mat(pal.leaf2));
            leaf3.position.set(-2.25, 0.32, 1.15);
            room.add(pot2, leaf3);
            [-0.35, 0.2].forEach(function (dx, i) {
                var stem = mesh(new THREE.CylinderGeometry(0.025, 0.03, 0.12, 8), mat(0xfff4e6), false);
                stem.position.set(-2.0 + dx, 0.06, 1.72 + i * 0.12);
                var cap = mesh(new THREE.SphereGeometry(0.07, 12, 8), mat(0xd97b6c), false);
                cap.position.set(-2.0 + dx, 0.13, 1.72 + i * 0.12);
                cap.scale.y = 0.6;
                room.add(stem, cap);
            });
        } else if (theme === 'night') {
            // 星星、月亮和暖灯
            var moon = mesh(new THREE.CircleGeometry(0.11, 24), mat(0xfff0c2, {roughness: 0.8}), false);
            moon.position.set(-1.15, 1.98, -2.276);
            room.add(moon);
            for (var i = 0; i < 7; i++) {
                var star = mesh(new THREE.CircleGeometry(0.018, 8), mat(0xffffff), false);
                star.position.set(-1.95 + (i * 0.13), 1.5 + (i % 3) * 0.18, -2.276);
                room.add(star);
            }
            var pole = mesh(new THREE.CylinderGeometry(0.03, 0.035, 1.5, 10), mat(0x8a6a4f));
            pole.position.set(2.25, 0.75, -1.95);
            var shade = mesh(new THREE.ConeGeometry(0.24, 0.3, 18, 1, true), mat(0xf0c98b));
            shade.position.set(2.25, 1.55, -1.95);
            room.add(pole, shade);
            var lampLight = new THREE.PointLight(0xffd9a0, 0.55, 5);
            lampLight.position.set(2.25, 1.45, -1.95);
            room.add(lampLight);
        }

        room.scale.set(0.9, 0.9, 0.9);
        return room;
    }

    /* ---------------- 宠物 ---------------- */

    function buildPet(key) {
        var cfg = SPECIES[key] || SPECIES.cat;
        var group = new THREE.Group();
        var bodyMat = mat(cfg.body);
        var bellyMat = mat(cfg.belly);
        var darkMat = mat(0x3d2b22, {roughness: 0.5});

        var body = mesh(new THREE.SphereGeometry(0.5, 32, 24), bodyMat);
        body.position.y = 0.62;
        body.scale.set(cfg.flipper ? 0.95 : 1, cfg.flipper ? 1.15 : 0.92, 0.95);
        group.add(body);

        var belly = mesh(new THREE.SphereGeometry(0.36, 28, 20), bellyMat, false);
        belly.position.set(0, 0.58, 0.28);
        belly.scale.set(0.86, 0.78, 0.5);
        group.add(belly);

        var headY = cfg.flipper ? 1.2 : 1.2;
        var head = mesh(new THREE.SphereGeometry(0.36, 32, 24), bodyMat);
        head.position.set(0, headY, 0.04);
        group.add(head);

        // 眼睛
        var eyes = [];
        [-0.145, 0.145].forEach(function (x) {
            var eye = mesh(new THREE.SphereGeometry(0.06, 16, 12), darkMat, false);
            eye.position.set(x, headY + 0.05, 0.345);
            eye.scale.z = 0.55;
            group.add(eye);
            eyes.push(eye);
            var dot = mesh(new THREE.SphereGeometry(0.016, 10, 8), mat(0xffffff, {roughness: 0.3}), false);
            dot.position.set(x + 0.016, headY + 0.07, 0.375);
            group.add(dot);
        });

        if (cfg.patches) {
            [-0.15, 0.15].forEach(function (x) {
                var patch = mesh(new THREE.SphereGeometry(0.105, 18, 14), mat(0x2f3542), false);
                patch.position.set(x, headY + 0.04, 0.325);
                patch.scale.set(1, 1.15, 0.35);
                patch.rotation.z = x < 0 ? 0.4 : -0.4;
                group.add(patch);
            });
        }

        // 口鼻 / 鸟喙
        if (cfg.beak) {
            var beak = mesh(new THREE.ConeGeometry(0.09, 0.2, 16), mat(cfg.beak), false);
            beak.rotation.x = Math.PI / 2;
            beak.position.set(0, headY - 0.12, 0.4);
            group.add(beak);
        } else {
            var muzzle = mesh(new THREE.SphereGeometry(0.14, 18, 14), mat(cfg.muzzle || 0xffffff), false);
            muzzle.position.set(0, headY - 0.12, 0.33);
            muzzle.scale.set(1.25, 0.85, 0.72);
            group.add(muzzle);
            var nose = mesh(new THREE.SphereGeometry(0.042, 12, 10), darkMat, false);
            nose.position.set(0, headY - 0.06, 0.44);
            group.add(nose);
        }

        // 耳朵
        var ears = [];
        var earPairs = [-1, 1];
        if (cfg.ear === 'triangle') {
            earPairs.forEach(function (dir) {
                var ear = mesh(new THREE.ConeGeometry(0.15, 0.3, 4), bodyMat);
                ear.position.set(dir * 0.21, headY + 0.33, 0.02);
                ear.rotation.y = Math.PI / 4;
                ear.rotation.z = dir * 0.16;
                group.add(ear);
                ears.push(ear);
                var inner = mesh(new THREE.ConeGeometry(0.08, 0.18, 4), mat(0xffc2ce), false);
                inner.position.set(dir * 0.2, headY + 0.33, 0.12);
                inner.rotation.y = Math.PI / 4;
                group.add(inner);
            });
        } else if (cfg.ear === 'floppy') {
            earPairs.forEach(function (dir) {
                var ear = mesh(new THREE.SphereGeometry(0.13, 18, 14), mat(0xa9c4e8));
                ear.position.set(dir * 0.3, headY + 0.12, 0);
                ear.scale.set(0.62, 1.5, 0.5);
                ear.rotation.z = dir * 0.35;
                group.add(ear);
                ears.push(ear);
            });
        } else if (cfg.ear === 'long') {
            earPairs.forEach(function (dir) {
                var ear = mesh(new THREE.CapsuleGeometry(0.085, 0.34, 6, 14), bodyMat);
                ear.position.set(dir * 0.14, headY + 0.46, -0.02);
                ear.rotation.z = dir * 0.12;
                group.add(ear);
                ears.push(ear);
                var inner = mesh(new THREE.CapsuleGeometry(0.045, 0.24, 6, 12), mat(0xffc2d4), false);
                inner.position.set(dir * 0.14, headY + 0.45, 0.05);
                inner.rotation.z = dir * 0.12;
                group.add(inner);
            });
        } else if (cfg.ear === 'roundBlack') {
            earPairs.forEach(function (dir) {
                var ear = mesh(new THREE.SphereGeometry(0.14, 20, 16), mat(0x2f3542));
                ear.position.set(dir * 0.26, headY + 0.28, 0);
                ear.scale.set(1, 1, 0.6);
                group.add(ear);
                ears.push(ear);
            });
        } else if (cfg.ear === 'bigRound') {
            earPairs.forEach(function (dir) {
                var ear = mesh(new THREE.SphereGeometry(0.17, 20, 16), bodyMat);
                ear.position.set(dir * 0.32, headY + 0.18, -0.02);
                ear.scale.set(0.7, 1.15, 0.42);
                ear.rotation.z = dir * 0.3;
                group.add(ear);
                ears.push(ear);
                var inner = mesh(new THREE.SphereGeometry(0.11, 16, 12), mat(0xffd9e2), false);
                inner.position.set(dir * 0.33, headY + 0.17, 0.03);
                inner.scale.set(0.6, 1.0, 0.3);
                inner.rotation.z = dir * 0.3;
                group.add(inner);
            });
        } else if (cfg.ear === 'tiny') {
            earPairs.forEach(function (dir) {
                var ear = mesh(new THREE.SphereGeometry(0.085, 16, 12), bodyMat);
                ear.position.set(dir * 0.23, headY + 0.3, 0);
                group.add(ear);
                ears.push(ear);
            });
        }

        // 脸颊
        if (cfg.cheeks) {
            earPairs.forEach(function (dir) {
                var cheek = mesh(new THREE.SphereGeometry(0.12, 16, 12), mat(cfg.cheeks), false);
                cheek.position.set(dir * 0.3, headY - 0.14, 0.22);
                cheek.scale.set(0.9, 0.8, 0.6);
                group.add(cheek);
            });
        }

        // 鳍
        if (cfg.flipper) {
            earPairs.forEach(function (dir) {
                var flipper = mesh(new THREE.BoxGeometry(0.1, 0.44, 0.2), bodyMat);
                flipper.position.set(dir * 0.5, 0.68, 0.02);
                flipper.rotation.z = dir * 0.22;
                group.add(flipper);
            });
        }

        // 尾巴
        var tailPivot = new THREE.Group();
        tailPivot.position.set(0, 0.72, -0.42);
        group.add(tailPivot);
        if (cfg.tail === 'long') {
            for (var i = 0; i < 5; i++) {
                var seg = mesh(new THREE.SphereGeometry(0.085 - i * 0.011, 14, 10), bodyMat);
                seg.position.set(0, 0.14 + i * 0.13, -0.05 - i * 0.05);
                tailPivot.add(seg);
            }
        } else if (cfg.tail === 'bushy') {
            var bushy = mesh(new THREE.ConeGeometry(0.2, 0.62, 18), bodyMat);
            bushy.position.set(0, 0.22, -0.16);
            bushy.rotation.x = -0.55;
            tailPivot.add(bushy);
            var tip = mesh(new THREE.SphereGeometry(0.14, 16, 12), mat(cfg.belly), false);
            tip.position.set(0, 0.48, -0.3);
            tailPivot.add(tip);
        } else if (cfg.tail === 'stub') {
            var stub = mesh(new THREE.SphereGeometry(0.11, 16, 12), bodyMat);
            stub.position.set(0, 0.06, -0.08);
            tailPivot.add(stub);
        } else if (cfg.tail === 'fluffy') {
            var fluff = mesh(new THREE.SphereGeometry(0.16, 18, 14), mat(cfg.belly));
            fluff.position.set(0, 0.04, -0.1);
            tailPivot.add(fluff);
        }

        // 脚
        var legY = cfg.shortLegs ? 0.1 : 0.12;
        var legColor = cfg.blackLimbs ? 0x2f3542 : cfg.body;
        [[-0.22, 0.24], [0.22, 0.24], [-0.22, -0.2], [0.22, -0.2]].forEach(function (pos) {
            var foot = mesh(new THREE.SphereGeometry(0.1, 14, 10), mat(legColor));
            foot.position.set(pos[0], legY, pos[1]);
            foot.scale.y = 0.7;
            group.add(foot);
        });

        if (cfg.blackLimbs) {
            [-0.5, 0.5].forEach(function (x) {
                var arm = mesh(new THREE.SphereGeometry(0.13, 14, 10), mat(0x2f3542));
                arm.position.set(x, 0.58, 0.22);
                arm.scale.set(0.7, 1.3, 0.7);
                group.add(arm);
            });
        }

        return {
            group: group,
            body: body,
            head: head,
            headY: headY,
            tailPivot: tailPivot,
            ears: ears,
            eyes: eyes
        };
    }

    /* 项圈颜色 */
    var COLLAR_COLORS = {
        peach: 0xef9b7f, mint: 0x7fc4a8, sky: 0x7fb0e6,
        butter: 0xecc95f, lavender: 0xa892cc, red: 0xd45f52
    };

    /* 头饰 + 项圈 + 等级皇冠 */
    function addAccessories(pet, level, accessoryCsv, collar) {
        var group = pet.group;
        var headY = pet.headY;
        var accList = (accessoryCsv || '').split(',').filter(function (v) {
            return v && v !== 'none';
        });

        // 项圈与名牌
        var collarMat = mat(COLLAR_COLORS[collar] || COLLAR_COLORS.peach, {roughness: 0.75});
        var collarMesh = mesh(new THREE.TorusGeometry(0.34, 0.05, 10, 32), collarMat);
        collarMesh.rotation.x = Math.PI / 2;
        collarMesh.position.set(0, 0.98, 0.02);
        group.add(collarMesh);
        var tag = mesh(new THREE.CylinderGeometry(0.045, 0.045, 0.018, 16), mat(0xf0c04e, {metalness: 0.4, roughness: 0.35}), false);
        tag.rotation.x = Math.PI / 2;
        tag.position.set(0.13, 0.88, 0.35);
        group.add(tag);

        // 等级皇冠（没有佩戴任何装饰时）
        if (level >= 5 && accList.length === 0) {
            var gold = mat(0xf0c04e, {metalness: 0.35, roughness: 0.35});
            var crown = new THREE.Group();
            var band = mesh(new THREE.CylinderGeometry(0.2, 0.2, 0.09, 18, 1, true), gold);
            band.position.y = 0.12;
            crown.add(band);
            for (var i = 0; i < 5; i++) {
                var angle = i / 5 * Math.PI * 2;
                var spike = mesh(new THREE.ConeGeometry(0.045, 0.15, 8), gold);
                spike.position.set(Math.cos(angle) * 0.18, 0.23, Math.sin(angle) * 0.18);
                crown.add(spike);
            }
            crown.position.set(0, headY + 0.34, 0.04);
            group.add(crown);
        }

        accList.forEach(function (accessory) {
            if (accessory === 'bow') {
                var pink = mat(0xef7f9e, {roughness: 0.8});
                [-1, 1].forEach(function (side) {
                    var wing = mesh(new THREE.SphereGeometry(0.11, 16, 12), pink);
                    wing.scale.set(1, 0.68, 0.55);
                    wing.position.set(side * 0.115, headY + 0.31, 0.17);
                    wing.rotation.z = side * 0.4;
                    group.add(wing);
                });
                var knot = mesh(new THREE.SphereGeometry(0.052, 12, 10), pink, false);
                knot.position.set(0, headY + 0.31, 0.18);
                group.add(knot);
            } else if (accessory === 'beret') {
                var beret = mesh(new THREE.SphereGeometry(0.3, 18, 12), mat(0xd98e6a, {roughness: 0.85}));
                beret.scale.set(1, 0.42, 1);
                beret.position.set(0.07, headY + 0.3, 0.01);
                beret.rotation.z = -0.12;
                group.add(beret);
                var stem = mesh(new THREE.CylinderGeometry(0.025, 0.02, 0.07, 10), mat(0xc47a57), false);
                stem.position.set(0.07, headY + 0.42, 0.01);
                group.add(stem);
                var beretRim = mesh(new THREE.TorusGeometry(0.285, 0.02, 8, 26), mat(0xc47a57));
                beretRim.rotation.x = Math.PI / 2;
                beretRim.position.set(0.07, headY + 0.18, 0.01);
                group.add(beretRim);
            } else if (accessory === 'straw') {
                var strawMat = mat(0xe3bd76, {roughness: 0.9});
                var brim = mesh(new THREE.CylinderGeometry(0.5, 0.5, 0.035, 24), strawMat);
                brim.position.set(0, headY + 0.3, 0.02);
                var top = mesh(new THREE.CylinderGeometry(0.26, 0.28, 0.16, 20), strawMat);
                top.position.set(0, headY + 0.39, 0.02);
                var ribbon = mesh(new THREE.CylinderGeometry(0.285, 0.285, 0.05, 20, 1, true), mat(0xe08b86));
                ribbon.position.set(0, headY + 0.33, 0.02);
                group.add(brim, top, ribbon);
            } else if (accessory === 'glasses') {
                var dark = mat(0x584a3f, {roughness: 0.5});
                [-1, 1].forEach(function (side) {
                    var ring = mesh(new THREE.TorusGeometry(0.095, 0.014, 8, 24), dark, false);
                    ring.position.set(side * 0.145, headY + 0.07, 0.372);
                    group.add(ring);
                });
                var bridge = mesh(new THREE.BoxGeometry(0.07, 0.014, 0.014), dark, false);
                bridge.position.set(0, headY + 0.075, 0.372);
                group.add(bridge);
            } else if (accessory === 'sunglasses') {
                var black = mat(0x2f2a28, {roughness: 0.3, metalness: 0.15});
                [-1, 1].forEach(function (side) {
                    var lens = mesh(new THREE.SphereGeometry(0.1, 18, 12), black, false);
                    lens.scale.set(1, 0.55, 0.16);
                    lens.position.set(side * 0.145, headY + 0.07, 0.378);
                    group.add(lens);
                });
                var nose = mesh(new THREE.BoxGeometry(0.08, 0.016, 0.016), black, false);
                nose.position.set(0, headY + 0.075, 0.382);
                group.add(nose);
                [-1, 1].forEach(function (side) {
                    var temple = mesh(new THREE.BoxGeometry(0.015, 0.012, 0.16), black, false);
                    temple.position.set(side * 0.25, headY + 0.09, 0.30);
                    group.add(temple);
                });
            } else if (accessory === 'wreath') {
                var wreath = mesh(new THREE.TorusGeometry(0.29, 0.038, 10, 30), mat(0x7fae74));
                wreath.rotation.x = Math.PI / 2;
                wreath.position.set(0, headY + 0.24, 0.03);
                group.add(wreath);
                var flowerColors = [0xf6b3c6, 0xfff3c4, 0xd9c2ea, 0xf6b3c6, 0xfff3c4];
                for (var f = 0; f < 5; f++) {
                    var fa = f / 5 * Math.PI * 2;
                    var flower = mesh(new THREE.SphereGeometry(0.055, 10, 8), mat(flowerColors[f]), false);
                    flower.position.set(Math.cos(fa) * 0.29, headY + 0.28, Math.sin(fa) * 0.29 + 0.03);
                    group.add(flower);
                }
            } else if (accessory === 'star') {
                var starShape = new THREE.Shape();
                for (var s = 0; s < 10; s++) {
                    var sr = s % 2 === 0 ? 0.1 : 0.045;
                    var sa = -Math.PI / 2 + s * Math.PI / 5;
                    if (s === 0) {
                        starShape.moveTo(Math.cos(sa) * sr, Math.sin(sa) * sr);
                    } else {
                        starShape.lineTo(Math.cos(sa) * sr, Math.sin(sa) * sr);
                    }
                }
                starShape.closePath();
                var starMesh = new THREE.Mesh(
                    new THREE.ExtrudeGeometry(starShape, {depth: 0.035, bevelEnabled: false}),
                    mat(0xf0c04e, {metalness: 0.4, roughness: 0.3})
                );
                starMesh.position.set(0.18, headY + 0.28, 0.16);
                starMesh.rotation.z = -0.2;
                group.add(starMesh);
            } else if (accessory === 'party') {
                var cone = mesh(new THREE.ConeGeometry(0.2, 0.4, 18), mat(0x8fb8e8));
                cone.position.set(0, headY + 0.52, 0.02);
                var pom = mesh(new THREE.SphereGeometry(0.05, 12, 10), mat(0xf6b3c6), false);
                pom.position.set(0, headY + 0.73, 0.02);
                group.add(cone, pom);
            } else if (accessory === 'halo') {
                var haloMat = new THREE.MeshStandardMaterial({
                    color: 0xf7d98f, emissive: 0x8a6a2f, emissiveIntensity: 0.4, roughness: 0.4
                });
                var halo = new THREE.Mesh(new THREE.TorusGeometry(0.25, 0.025, 10, 32), haloMat);
                halo.rotation.x = Math.PI / 2;
                halo.position.set(0, headY + 0.52, 0.02);
                group.add(halo);
            } else if (accessory === 'earmuffs') {
                var muffMat = mat(0xf0a3b5, {roughness: 0.85});
                [-1, 1].forEach(function (side) {
                    var muff = mesh(new THREE.SphereGeometry(0.13, 14, 10), muffMat);
                    muff.position.set(side * 0.34, headY + 0.1, 0.02);
                    group.add(muff);
                });
                var arch = mesh(new THREE.TorusGeometry(0.36, 0.025, 8, 24, Math.PI), muffMat);
                arch.position.set(0, headY + 0.12, -0.04);
                group.add(arch);
            } else if (accessory === 'bell') {
                var bell = mesh(new THREE.SphereGeometry(0.07, 14, 12), mat(0xf0c04e, {metalness: 0.4, roughness: 0.3}));
                bell.position.set(0, 0.85, 0.43);
                var bellTop = mesh(new THREE.CylinderGeometry(0.025, 0.02, 0.05, 10), mat(0xd9a441), false);
                bellTop.position.set(0, 0.92, 0.43);
                group.add(bell, bellTop);
            } else if (accessory === 'scarf') {
                var scarfMat = mat(0xd96b5f, {roughness: 0.9});
                var scarf = mesh(new THREE.TorusGeometry(0.34, 0.07, 10, 32), scarfMat);
                scarf.rotation.x = Math.PI / 2;
                scarf.position.set(0, 0.97, 0.02);
                var tail = mesh(new THREE.BoxGeometry(0.13, 0.3, 0.04), scarfMat);
                tail.position.set(0.13, 0.79, 0.44);
                tail.rotation.z = 0.22;
                group.add(scarf, tail);
            } else if (accessory === 'bowtie') {
                var tieMat = mat(0x8f4a5c, {roughness: 0.7});
                [-1, 1].forEach(function (side) {
                    var part = mesh(new THREE.SphereGeometry(0.1, 14, 10), tieMat, false);
                    part.scale.set(1.15, 0.62, 0.35);
                    part.position.set(side * 0.09, 0.88, 0.43);
                    part.rotation.z = side * 0.35;
                    group.add(part);
                });
                var tieKnot = mesh(new THREE.BoxGeometry(0.055, 0.055, 0.045), tieMat, false);
                tieKnot.position.set(0, 0.88, 0.45);
                group.add(tieKnot);
            } else if (accessory === 'medal') {
                var ribbon = mesh(new THREE.BoxGeometry(0.1, 0.14, 0.02), mat(0xd96b5f), false);
                ribbon.position.set(0, 0.83, 0.44);
                var medal = mesh(new THREE.CylinderGeometry(0.062, 0.062, 0.022, 20), mat(0xf0c04e, {metalness: 0.45, roughness: 0.3}), false);
                medal.rotation.x = Math.PI / 2;
                medal.position.set(0, 0.75, 0.47);
                var medalStar = mesh(new THREE.CircleGeometry(0.028, 5), mat(0xfff3c4), false);
                medalStar.position.set(0, 0.75, 0.483);
                group.add(ribbon, medal, medalStar);
            } else if (accessory === 'cape') {
                var capeMat = new THREE.MeshStandardMaterial({
                    color: 0xa84e5c, roughness: 0.85, side: THREE.DoubleSide
                });
                var cape = new THREE.Mesh(new THREE.PlaneGeometry(0.78, 0.52), capeMat);
                cape.position.set(0, 0.72, -0.49);
                cape.rotation.x = -0.1;
                group.add(cape);
                var clasp = mesh(new THREE.TorusGeometry(0.035, 0.012, 8, 18), mat(0xf0c04e, {metalness: 0.45, roughness: 0.3}), false);
                clasp.position.set(0, 0.95, 0.34);
                group.add(clasp);
            } else if (accessory === 'wings') {
                var wingMat = mat(0xfffdf7, {roughness: 0.7, transparent: true, opacity: 0.92});
                [-1, 1].forEach(function (side) {
                    var w = mesh(new THREE.SphereGeometry(0.21, 16, 12), wingMat);
                    w.scale.set(0.9, 0.65, 0.28);
                    w.position.set(side * 0.4, 0.99, -0.16);
                    w.rotation.z = side * 0.62;
                    group.add(w);
                });
            } else if (accessory === 'backpack') {
                var pack = mesh(new THREE.BoxGeometry(0.32, 0.34, 0.16), mat(0x8fa9c9));
                pack.position.set(0, 0.78, -0.52);
                var handle = mesh(new THREE.TorusGeometry(0.07, 0.015, 6, 16, Math.PI), mat(0x6d8bab), false);
                handle.position.set(0, 0.98, -0.56);
                group.add(pack, handle);
                [-1, 1].forEach(function (side) {
                    var strap = mesh(new THREE.BoxGeometry(0.06, 0.34, 0.03), mat(0x7f9fc4), false);
                    strap.position.set(side * 0.2, 0.85, 0.43);
                    group.add(strap);
                });
            } else if (accessory === 'bib') {
                var bib = mesh(new THREE.SphereGeometry(0.17, 20, 14), mat(0xa9d8c6, {roughness: 0.9}));
                bib.scale.set(1, 0.95, 0.12);
                bib.position.set(0, 0.8, 0.45);
                var bibHeart = mesh(new THREE.CircleGeometry(0.035, 16), mat(0xf3b39a), false);
                bibHeart.position.set(0, 0.8, 0.472);
                group.add(bib, bibHeart);
            } else if (accessory === 'flower') {
                var petalColors = [0xf6b3c6, 0xfff3c4, 0xf6b3c6, 0xfff3c4];
                for (var p = 0; p < 4; p++) {
                    var pa = p / 4 * Math.PI * 2;
                    var petal = mesh(new THREE.SphereGeometry(0.048, 10, 8), mat(petalColors[p]), false);
                    petal.position.set(-0.26 + Math.cos(pa) * 0.045, headY + 0.12 + Math.sin(pa) * 0.045, 0.28);
                    group.add(petal);
                }
                var core = mesh(new THREE.SphereGeometry(0.032, 10, 8), mat(0xf0c04e), false);
                core.position.set(-0.26, headY + 0.12, 0.3);
                group.add(core);
            }
        });
    }

    /* 小屋摆件（挂到房间组内，跟随房间缩放） */
    function addRoomProps(parent, props) {
        if (!props) {
            return;
        }
        if (props.indexOf('ball') >= 0) {
            var ball = mesh(new THREE.SphereGeometry(0.14, 18, 14), mat(0xe8896f), false);
            ball.position.set(-2.3, 0.14, 1.5);
            var stripe = mesh(new THREE.TorusGeometry(0.14, 0.02, 8, 24), mat(0xfff6e8), false);
            stripe.rotation.x = Math.PI / 2;
            stripe.position.copy(ball.position);
            parent.add(ball, stripe);
        }
        if (props.indexOf('yarn') >= 0) {
            var yarn = mesh(new THREE.SphereGeometry(0.13, 16, 12), mat(0xb9a7d6), false);
            yarn.position.set(-1.85, 0.13, 1.8);
            parent.add(yarn);
            for (var i = 0; i < 2; i++) {
                var thread = mesh(new THREE.TorusGeometry(0.125, 0.012, 6, 24), mat(0xd9cbe8), false);
                thread.position.copy(yarn.position);
                thread.rotation.set(0.6 + i, 0.3 + i, 0.4);
                parent.add(thread);
            }
        }
        if (props.indexOf('frame') >= 0) {
            var frameOuter = mesh(new THREE.BoxGeometry(0.5, 0.4, 0.04), mat(0xb98a5f));
            frameOuter.position.set(2.3, 1.62, -2.25);
            var photo = mesh(new THREE.PlaneGeometry(0.4, 0.3), mat(0xd7e8f5, {roughness: 1}), false);
            photo.position.set(2.3, 1.62, -2.225);
            var heart = mesh(new THREE.CircleGeometry(0.06, 3), mat(0xf3b39a), false);
            heart.position.set(2.3, 1.62, -2.22);
            heart.rotation.z = Math.PI;
            parent.add(frameOuter, photo, heart);
        }
        if (props.indexOf('garland') >= 0) {
            var colors = [0xf3b39a, 0xf7e2a6, 0xa9b89a, 0xc9b8dd, 0xf08fa8];
            for (var f = 0; f < 8; f++) {
                var flag = mesh(new THREE.ConeGeometry(0.075, 0.16, 3), mat(colors[f % colors.length]), false);
                flag.rotation.z = Math.PI;
                flag.position.set(-2.1 + f * 0.6, 2.62, -2.24);
                parent.add(flag);
            }
        }
    }

    /* 宠物名字门牌：木质挂牌 + 吊绳 */
    function addNameplate(parent, name) {
        if (!name) {
            return;
        }
        var canvas = document.createElement('canvas');
        canvas.width = 1024;
        canvas.height = 320;
        var ctx = canvas.getContext('2d');

        // 木牌底
        var wood = ctx.createLinearGradient(0, 0, 0, 320);
        wood.addColorStop(0, '#d3a171');
        wood.addColorStop(0.55, '#c08b58');
        wood.addColorStop(1, '#a97446');
        ctx.fillStyle = wood;
        ctx.strokeStyle = '#8a5b36';
        ctx.lineWidth = 14;
        if (ctx.roundRect) {
            ctx.beginPath();
            ctx.roundRect(18, 18, 988, 284, 46);
            ctx.fill();
            ctx.stroke();
        } else {
            ctx.fillRect(18, 18, 988, 284);
            ctx.strokeRect(18, 18, 988, 284);
        }
        // 木纹
        ctx.strokeStyle = 'rgba(120, 78, 44, .18)';
        ctx.lineWidth = 4;
        for (var g = 0; g < 6; g++) {
            ctx.beginPath();
            ctx.moveTo(60, 70 + g * 38);
            ctx.bezierCurveTo(300, 52 + g * 40, 700, 88 + g * 38, 960, 66 + g * 40);
            ctx.stroke();
        }

        // 小爪印
        ctx.fillStyle = 'rgba(255, 246, 228, .82)';
        [[118, 150], [152, 132], [186, 132], [218, 152], [168, 190]].forEach(function (p, idx) {
            ctx.beginPath();
            ctx.arc(p[0], p[1], idx === 4 ? 25 : 15, 0, Math.PI * 2);
            ctx.fill();
        });

        // 文字
        ctx.fillStyle = '#fff6e6';
        ctx.shadowColor = 'rgba(100, 60, 30, .45)';
        ctx.shadowBlur = 8;
        ctx.shadowOffsetY = 3;
        var text = name + ' 的小屋';
        var fontSize = 108;
        ctx.font = 'bold ' + fontSize + 'px "KaiTi", "楷体", serif';
        while (fontSize > 54 && ctx.measureText(text).width > 690) {
            fontSize -= 8;
            ctx.font = 'bold ' + fontSize + 'px "KaiTi", "楷体", serif';
        }
        ctx.textAlign = 'center';
        ctx.textBaseline = 'middle';
        ctx.fillText(text, 600, 168);

        var texture = new THREE.CanvasTexture(canvas);
        texture.encoding = THREE.sRGBEncoding;
        texture.minFilter = THREE.LinearFilter;
        var plate = new THREE.Mesh(
            new THREE.PlaneGeometry(1.5, 0.47),
            new THREE.MeshBasicMaterial({map: texture, transparent: true})
        );
        plate.position.set(0.05, 2.24, -2.235);
        parent.add(plate);

        // 吊绳与钉子
        var ropeMat = mat(0xd8c3a5, {roughness: 0.9});
        [-1, 1].forEach(function (side) {
            var rope = mesh(new THREE.CylinderGeometry(0.009, 0.009, 0.43, 6), ropeMat, false);
            rope.position.set(side * 0.18, 2.57, -2.24);
            rope.rotation.z = side * 1.01;
            parent.add(rope);
        });
        var nail = mesh(new THREE.SphereGeometry(0.025, 10, 8), mat(0x8a6a4f, {metalness: 0.4}), false);
        nail.position.set(0.05, 2.71, -2.24);
        parent.add(nail);
    }

    /* ---------------- 场景 ---------------- */

    function initScene(el) {
        var key = el.getAttribute('data-model') || 'cat';
        var status = el.getAttribute('data-status') || 'NORMAL';
        var level = parseInt(el.getAttribute('data-level') || '1', 10);
        var theme = el.getAttribute('data-theme') || 'cream';
        var name = el.getAttribute('data-name') || '';
        var accessory = el.getAttribute('data-accessory') || 'none';
        var collar = el.getAttribute('data-collar') || 'peach';
        var props = el.getAttribute('data-props') || '';
        var react = el.getAttribute('data-react') || '';
        var showcase = el.getAttribute('data-mode') === 'showcase';

        var width = el.clientWidth || 560;
        var height = el.clientHeight || 340;

        var renderer = new THREE.WebGLRenderer({antialias: true, alpha: true});
        renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, showcase ? 1.6 : 2));
        renderer.setSize(width, height);
        renderer.outputEncoding = THREE.sRGBEncoding;
        renderer.toneMapping = THREE.ACESFilmicToneMapping;
        renderer.toneMappingExposure = 0.95;
        renderer.shadowMap.enabled = true;
        renderer.shadowMap.type = THREE.PCFSoftShadowMap;
        el.appendChild(renderer.domElement);

        var scene = new THREE.Scene();
        var camera = new THREE.PerspectiveCamera(40, width / height, 0.1, 80);
        if (showcase) {
            camera.position.set(0, 2.5, 6.0);
            camera.lookAt(0, 0.85, 0);
        } else {
            camera.position.set(0, 2.8, 6.6);
            camera.lookAt(0, 0.85, 0);
        }

        scene.add(new THREE.HemisphereLight(0xffffff, 0xcdd8ee, 0.5));
        var dirLight = new THREE.DirectionalLight(0xfff0d8, 0.9);
        dirLight.position.set(3, 6, 4.5);
        dirLight.castShadow = true;
        dirLight.shadow.mapSize.width = 1024;
        dirLight.shadow.mapSize.height = 1024;
        dirLight.shadow.camera.left = -5;
        dirLight.shadow.camera.right = 5;
        dirLight.shadow.camera.top = 6;
        dirLight.shadow.camera.bottom = -2;
        dirLight.shadow.camera.near = 0.5;
        dirLight.shadow.camera.far = 20;
        dirLight.shadow.bias = -0.0015;
        scene.add(dirLight);
        var fill = new THREE.DirectionalLight(0xdfe8ff, 0.18);
        fill.position.set(-4, 3, 2);
        scene.add(fill);

        var room = buildRoom(showcase, theme);
        scene.add(room);
        addRoomProps(room, props);
        addNameplate(room, name);
        var pet = buildPet(key);
        addAccessories(pet, level, accessory, collar);
        scene.add(pet.group);

        var weak = status === 'WEAK';
        var hungry = status === 'HUNGRY';
        var low = status === 'LOW';
        pet.group.position.set(0, 0, 0.28);
        pet.group.scale.set(1.08, 1.08, 1.08);
        if (weak) {
            pet.group.rotation.z = -0.1;
        }

        var clock = new THREE.Clock();
        var walkRadius = showcase ? 0 : (weak ? 0 : (hungry ? 0.7 : 1.0));
        var walkSpeed = showcase ? 0.26 : (weak ? 0 : (hungry ? 0.2 : 0.32));
        var bodyBaseY = pet.body.scale.y;
        var headBaseY = pet.head.position.y;
        var reaction = null;
        var particles = [];
        var running = true;

        function spawnHearts() {
            for (var i = 0; i < 6; i++) {
                var heart = mesh(new THREE.SphereGeometry(0.05, 10, 8), mat(0xff8fab, {transparent: true, opacity: 0.95}), false);
                heart.position.set((Math.random() - 0.5) * 0.5, 1.4 + Math.random() * 0.2, 0.35);
                scene.add(heart);
                particles.push({
                    mesh: heart,
                    vy: 0.008 + Math.random() * 0.006,
                    drift: (Math.random() - 0.5) * 0.004,
                    life: 1
                });
            }
        }

        function triggerReaction(type) {
            reaction = {type: type, start: clock.getElapsedTime(), duration: type === 'play' ? 1.1 : 0.9};
            if (type === 'feed' || type === 'item' || type === 'click') {
                spawnHearts();
            }
        }
        // 供异步互动脚本调用，避免整页刷新后丢失动画
        el._petReaction = triggerReaction;

        function animate() {
            if (!running) {
                return;
            }
            requestAnimationFrame(animate);
            var t = clock.getElapsedTime();

            // 呼吸与头部微动
            pet.body.scale.y = bodyBaseY * (1 + 0.02 * Math.sin(t * 2.1));
            pet.head.position.y = headBaseY + 0.018 * Math.sin(t * 2.1 + 0.7);

            // 尾巴
            pet.tailPivot.rotation.y = Math.sin(t * 2.6) * 0.4;
            pet.tailPivot.rotation.x = Math.sin(t * 1.7) * 0.12;

            // 耳朵
            pet.ears.forEach(function (ear, index) {
                ear.rotation.z += Math.sin(t * 1.3 + index) * 0.0015;
            });

            // 眨眼
            var blink = (t % 4.2) > 4.0;
            pet.eyes.forEach(function (eye) {
                eye.scale.y = blink ? 0.18 : 1;
            });

            // 行走
            var baseY = 0;
            if (walkRadius > 0) {
                var angle = t * walkSpeed;
                var x = Math.cos(angle) * walkRadius;
                var z = Math.sin(angle) * 0.5 + 0.2;
                pet.group.position.x = x;
                pet.group.position.z = z;
                pet.group.rotation.y = Math.atan2(-Math.sin(angle), Math.cos(angle));
                baseY = Math.abs(Math.sin(t * 6)) * 0.02;
            } else if (showcase && !reaction) {
                // 首页展示时面朝镜头，轻轻左右张望
                pet.group.rotation.y = Math.sin(t * 0.5) * 0.16;
            }
            pet.group.position.y = baseY;
            var baseRotation = pet.group.rotation.y;

            // 反应动画
            if (reaction) {
                var k = (t - reaction.start) / reaction.duration;
                if (k >= 1) {
                    reaction = null;
                    pet.group.position.y = baseY;
                } else {
                    if (reaction.type === 'play') {
                        // 一次完整的跳跃转圈，避免原先每帧累加导致旋转过快
                        pet.group.rotation.y = baseRotation + Math.PI * 2 * Math.min(1, k);
                        pet.group.position.y = baseY + Math.sin(Math.PI * k) * 0.5;
                    } else {
                        pet.group.position.y = baseY + Math.abs(Math.sin(k * Math.PI * 2)) * 0.32;
                    }
                    pet.head.rotation.z = Math.sin(k * Math.PI * 4) * 0.12;
                }
            } else {
                pet.head.rotation.z *= 0.9;
            }

            // 爱心粒子
            for (var i = particles.length - 1; i >= 0; i--) {
                var p = particles[i];
                p.life -= 0.012;
                p.mesh.position.y += p.vy;
                p.mesh.position.x += p.drift;
                p.mesh.material.opacity = Math.max(0, p.life);
                p.mesh.scale.setScalar(0.7 + (1 - p.life) * 0.8);
                if (p.life <= 0) {
                    scene.remove(p.mesh);
                    particles.splice(i, 1);
                }
            }

            renderer.render(scene, camera);
        }

        // 点击小屋：宠物回应一下
        el.addEventListener('pointerdown', function () {
            triggerReaction('click');
        });

        if (react === 'feed' || react === 'play' || react === 'item') {
            setTimeout(function () { triggerReaction(react); }, 450);
        }

        function resize() {
            var w = el.clientWidth || width;
            var h = el.clientHeight || height;
            camera.aspect = w / h;
            camera.updateProjectionMatrix();
            renderer.setSize(w, h);
        }

        if (window.ResizeObserver) {
            new ResizeObserver(resize).observe(el);
        } else {
            window.addEventListener('resize', resize);
        }

        document.addEventListener('visibilitychange', function () {
            if (document.hidden) {
                running = false;
            } else if (!running) {
                running = true;
                clock.getDelta();
                animate();
            }
        });

        animate();
    }

    function mount(el) {
        if (!window.THREE || !hasWebGL()) {
            fallback(el);
            return;
        }
        try {
            initScene(el);
        } catch (e) {
            if (window.console) {
                console.warn('3D 场景初始化失败，已降级为图片', e);
            }
            fallback(el);
        }
    }

    function mountAll() {
        var nodes = document.querySelectorAll('.pet-scene[data-model]');
        for (var i = 0; i < nodes.length; i++) {
            mount(nodes[i]);
        }
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', mountAll);
    } else {
        mountAll();
    }

    window.PetRoom = {mount: mount, mountAll: mountAll};
})();
