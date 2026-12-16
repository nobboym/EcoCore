# EcoCore command, permission and API reference

Paper · v1.1.0 · [nob_boy](https://github.com/nobboym) · [Setup](README.md) · [Latest release](https://github.com/nobboym/EcoCore/releases/latest)

[Commands](#commands) · [Permissions](#permissions) · [Integrations and API](#integrations-and-api) · [Placeholders](#placeholders)

## Commands

The first commands are provided by EcoCore. The rest come from the bundled EssentialsX core. Core checks may include additional permissions for arguments, targets and configuration. `ecocore.admin` also covers the EcoCore administrative checks. The core retains its own permission rules.

Remote Ender Chest access requires `essentials.enderchest` even for `/ec`. Other players’ storage requires `essentials.enderchest.others`, and modifying it requires `essentials.enderchest.modify`. If EasyEnderChest is also installed, check which plugin owns the alias.

### Registered commands

| Command | Aliases | Base access |
| --- | --- | --- |
| `/ecocore` | `/ees` | See actions |
| `/rtp` | — | `ecocore.rtp` |
| `/payhistory` | `/paylog` | `ecocore.history.pay` |
| `/homehistory` | `/homelog` | `ecocore.history.home` |
| `/homelimit` | — | `ecocore.homelimit` |
| `/wallet` | — | `ecocore.wallet + essentials.balance` |
| `/paystats` | — | `ecocore.paystats + ecocore.history.pay` |
| `/homelist` | — | `ecocore.homelist + essentials.home` |
| `/homeinfo` | — | `ecocore.homeinfo + essentials.home` |
| `/cooldowns` | — | `ecocore.cooldowns` |
| `/mystats` | — | `ecocore.mystats` |
| `/ecoplaceholders` | — | `ecocore.ecoplaceholders` |
| `/afk` | `/eafk, /away, /eaway` | `essentials.afk` |
| `/antioch` | `/eantioch, /grenade, /egrenade, /tnt, /etnt` | `essentials.antioch` |
| `/anvil` | `/eanvil` | `essentials.anvil` |
| `/back` | `/eback, /return, /ereturn` | `essentials.back` |
| `/backup` | `/ebackup` | `essentials.backup` |
| `/balance` | `/bal, /ebal, /ebalance, /money, /emoney` | `essentials.balance` |
| `/balancetop` | `/ebalancetop, /baltop, /ebaltop` | `essentials.balancetop` |
| `/ban` | `/eban` | `essentials.ban` |
| `/banip` | `/ebanip` | `essentials.banip` |
| `/beezooka` | `/ebeezooka, /beecannon, /ebeecannon` | `essentials.beezooka` |
| `/book` | `/ebook` | `essentials.book` |
| `/bottom` | `/ebottom` | `essentials.bottom` |
| `/break` | `/ebreak` | `essentials.break` |
| `/broadcast` | `/bc, /ebc, /bcast, /ebcast, /ebroadcast, /shout, /eshout` | `essentials.broadcast` |
| `/broadcastworld` | `/bcw, /ebcw, /bcastw, /ebcastw, /ebroadcastworld, /shoutworld, /eshoutworld` | `essentials.broadcastworld` |
| `/bigtree` | `/ebigtree, /largetree, /elargetree` | `essentials.bigtree` |
| `/burn` | `/eburn` | `essentials.burn` |
| `/cartographytable` | `/ecartographytable, /carttable, /ecarttable` | `essentials.cartographytable` |
| `/clearinventory` | `/ci, /eci, /clean, /eclean, /clear, /eclear, /clearinvent, /eclearinvent, /eclearinventory` | `essentials.clearinventory` |
| `/clearinventoryconfirmtoggle` | `/eclearinventoryconfirmtoggle, /clearinventoryconfirmoff, /eclearinventoryconfirmoff, /clearconfirmoff, /eclearconfirmoff, /clearconfirmon, /eclearconfirmon, /clearconfirm, /eclearconfirm` | `essentials.clearinventoryconfirmtoggle` |
| `/condense` | `/econdense, /compact, /ecompact, /blocks, /eblocks, /toblocks, /etoblocks` | `essentials.condense` |
| `/compass` | `/ecompass, /direction, /edirection` | `essentials.compass` |
| `/createkit` | `/kitcreate, /createk, /kc, /ck` | `essentials.createkit` |
| `/customtext` | — | `essentials.customtext` |
| `/delhome` | `/edelhome, /remhome, /eremhome, /rmhome, /ermhome` | `essentials.delhome` |
| `/deljail` | `/edeljail, /remjail, /eremjail, /rmjail, /ermjail` | `essentials.deljail` |
| `/delkit` | `/edelkit, /remkit, /eremkit, /rmkit, /ermkit, /deletekit, /edeletekit` | `essentials.delkit` |
| `/delwarp` | `/edelwarp, /remwarp, /eremwarp, /rmwarp, /ermwarp` | `essentials.delwarp` |
| `/depth` | `/edepth, /height, /eheight` | `essentials.depth` |
| `/disposal` | `/edisposal, /trash, /etrash` | `essentials.disposal` |
| `/eco` | `/eeco, /economy, /eeconomy` | `essentials.eco` |
| `/enchant` | `/eenchant, /enchantment, /eenchantment` | `essentials.enchant` |
| `/enderchest` | `/echest, /eechest, /eenderchest, /endersee, /eendersee, /ec, /eec` | `essentials.enderchest` |
| `/essentials` | `/eessentials, /ess, /eess, /essversion` | `essentials.essentials` |
| `/exp` | `/eexp, /xp` | `essentials.exp` |
| `/ext` | `/eext, /extinguish, /eextinguish` | `essentials.ext` |
| `/feed` | `/eat, /eeat, /efeed` | `essentials.feed` |
| `/fly` | `/efly` | `essentials.fly` |
| `/fireball` | `/efireball, /fireentity, /efireentity, /fireskull, /efireskull` | `essentials.fireball` |
| `/firework` | `/efirework` | `essentials.firework` |
| `/gamemode` | `/adventure, /eadventure, /adventuremode, /eadventuremode, /creative, /ecreative, /eecreative, /creativemode, /ecreativemode, /egamemode, /gm, /egm, /gma, /egma, /gmc, /egmc, /gms, /egms, /gmt, /egmt, /survival, /esurvival, /survivalmode, /esurvivalmode, /gmsp, /sp, /egmsp, /spec, /spectator` | `essentials.gamemode` |
| `/gc` | `/lag, /elag, /egc, /mem, /emem, /memory, /ememory, /uptime, /euptime, /tps, /etps, /entities, /eentities` | `essentials.gc` |
| `/getpos` | `/coords, /egetpos, /position, /eposition, /whereami, /ewhereami, /getlocation, /egetlocation, /getloc, /egetloc` | `essentials.getpos` |
| `/give` | `/egive` | `essentials.give` |
| `/god` | `/egod, /godmode, /egodmode, /tgm, /etgm` | `essentials.god` |
| `/grindstone` | `/egrindstone` | `essentials.grindstone` |
| `/hat` | `/ehat, /head, /ehead` | `essentials.hat` |
| `/heal` | `/eheal` | `essentials.heal` |
| `/help` | `/ehelp` | `essentials.help` |
| `/helpop` | `/ac, /eac, /amsg, /eamsg, /ehelpop` | `essentials.helpop` |
| `/home` | `/ehome, /homes, /ehomes` | `essentials.home` |
| `/ice` | `/eice, /efreeze` | `essentials.ice` |
| `/ignore` | `/eignore, /unignore, /eunignore, /delignore, /edelignore, /remignore, /eremignore, /rmignore, /ermignore` | `essentials.ignore` |
| `/info` | `/about, /eabout, /ifo, /eifo, /einfo, /inform, /einform, /news, /enews` | `essentials.info` |
| `/invsee` | `/einvsee` | `essentials.invsee` |
| `/item` | `/i, /eitem, /ei` | `essentials.item` |
| `/itemdb` | `/dura, /edura, /durability, /edurability, /eitemdb, /itemno, /eitemno` | `essentials.itemdb` |
| `/itemlore` | `/lore, /elore, /ilore, /eilore, /eitemlore` | `essentials.itemlore` |
| `/itemname` | `/iname, /einame, /eitemname, /itemrename, /irename, /eitemrename, /eirename` | `essentials.itemname` |
| `/jailedplayers` | `/ejailedplayers, /ejailed, /ejp` | `essentials.jailedplayers` |
| `/jails` | `/ejails` | `essentials.jails` |
| `/jump` | `/j, /ej, /ejump, /jumpto, /ejumpto` | `essentials.jump` |
| `/kick` | `/ekick` | `essentials.kick` |
| `/kickall` | `/ekickall` | `essentials.kickall` |
| `/kill` | `/ekill` | `essentials.kill` |
| `/kit` | `/ekit, /kits, /ekits` | `essentials.kit` |
| `/kitreset` | `/ekitreset, /kitr, /ekitr, /resetkit, /eresetkit` | `essentials.kitreset` |
| `/kittycannon` | `/ekittycannon` | `essentials.kittycannon` |
| `/lightning` | `/elightning, /shock, /eshock, /smite, /esmite, /strike, /estrike, /thor, /ethor` | `essentials.lightning` |
| `/list` | `/elist, /online, /eonline, /playerlist, /eplayerlist, /plist, /eplist, /who, /ewho` | `essentials.list` |
| `/loom` | `/eloom` | `essentials.loom` |
| `/mail` | `/email, /eemail, /memo, /ememo` | `essentials.mail` |
| `/me` | `/action, /eaction, /describe, /edescribe, /eme` | `essentials.me` |
| `/more` | `/emore` | `essentials.more` |
| `/motd` | `/emotd` | `essentials.motd` |
| `/msg` | `/w, /m, /t, /pm, /emsg, /epm, /tell, /etell, /whisper, /ewhisper` | `essentials.msg` |
| `/msgtoggle` | `/emsgtoggle` | `essentials.msgtoggle` |
| `/mute` | `/emute, /silence, /esilence, /unmute, /eunmute` | `essentials.mute` |
| `/near` | `/enear, /nearby, /enearby` | `essentials.near` |
| `/nick` | `/enick, /nickname, /enickname` | `essentials.nick` |
| `/nuke` | `/enuke` | `essentials.nuke` |
| `/tpoffline` | `/otp, /offlinetp, /tpoff, /tpoffline, /etpoffline` | `essentials.tpoffline` |
| `/pay` | `/epay` | `essentials.pay` |
| `/paytoggle` | `/epaytoggle, /payoff, /epayoff, /payon, /epayon` | `essentials.paytoggle` |
| `/payconfirmtoggle` | `/epayconfirmtoggle, /payconfirmoff, /epayconfirmoff, /payconfirmon, /epayconfirmon, /payconfirm, /epayconfirm` | `essentials.payconfirmtoggle` |
| `/ping` | `/echo, /eecho, /eping, /pong, /epong` | `essentials.ping` |
| `/playtime` | `/eplaytime` | `essentials.playtime` |
| `/potion` | `/epotion, /elixer, /eelixer` | `essentials.potion` |
| `/powertool` | `/epowertool, /pt, /ept` | `essentials.powertool` |
| `/powertoollist` | `/epowertoollist, /ptlist, /eptlist` | `essentials.powertoollist` |
| `/powertooltoggle` | `/epowertooltoggle, /ptt, /eptt, /pttoggle, /epttoggle` | `essentials.powertooltoggle` |
| `/ptime` | `/playertime, /eplayertime, /eptime` | `essentials.ptime` |
| `/pweather` | `/playerweather, /eplayerweather, /epweather` | `essentials.pweather` |
| `/r` | `/er, /reply, /ereply` | Core check |
| `/rtoggle` | `/ertoggle, /replytoggle, /ereplytoggle` | `essentials.rtoggle` |
| `/realname` | `/erealname` | `essentials.realname` |
| `/recipe` | `/formula, /eformula, /method, /emethod, /erecipe, /recipes, /erecipes` | `essentials.recipe` |
| `/remove` | `/eremove, /butcher, /ebutcher, /killall, /ekillall, /mobkill, /emobkill` | `essentials.remove` |
| `/renamehome` | `/erenamehome` | `essentials.renamehome` |
| `/repair` | `/fix, /efix, /erepair` | `essentials.repair` |
| `/rest` | `/erest` | `essentials.rest` |
| `/rules` | `/erules` | `essentials.rules` |
| `/seen` | `/eseen, /ealts, /alts` | `essentials.seen` |
| `/sell` | `/esell` | `essentials.sell` |
| `/sethome` | `/esethome, /createhome, /ecreatehome` | `essentials.sethome` |
| `/setjail` | `/esetjail, /createjail, /ecreatejail` | `essentials.setjail` |
| `/settpr` | `/esettpr, /settprandom, /esettprandom` | `essentials.settpr` |
| `/setwarp` | `/createwarp, /ecreatewarp, /esetwarp` | `essentials.setwarp` |
| `/setworth` | `/esetworth` | `essentials.setworth` |
| `/showkit` | `/kitpreview, /preview, /kitshow` | `essentials.showkit` |
| `/editsign` | `/sign, /esign, /eeditsign` | `essentials.editsign` |
| `/skull` | `/eskull, /playerskull, /eplayerskull, /head, /ehead` | `essentials.skull` |
| `/smithingtable` | `/esmithingtable, /smithtable, /esmithtable` | `essentials.smithingtable` |
| `/socialspy` | `/esocialspy` | `essentials.socialspy` |
| `/spawner` | `/changems, /echangems, /espawner, /mobspawner, /emobspawner` | `essentials.spawner` |
| `/spawnmob` | `/mob, /emob, /spawnentity, /espawnentity, /espawnmob` | `essentials.spawnmob` |
| `/speed` | `/flyspeed, /eflyspeed, /fspeed, /efspeed, /espeed, /walkspeed, /ewalkspeed, /wspeed, /ewspeed` | `essentials.speed` |
| `/stonecutter` | `/estonecutter` | `essentials.stonecutter` |
| `/sudo` | `/esudo` | `essentials.sudo` |
| `/suicide` | `/esuicide` | `essentials.suicide` |
| `/tempban` | `/etempban` | `essentials.tempban` |
| `/tempbanip` | `/etempbanip` | `essentials.tempbanip` |
| `/thunder` | `/ethunder` | `essentials.thunder` |
| `/time` | `/day, /eday, /night, /enight, /etime` | `essentials.time` |
| `/togglejail` | `/jail, /ejail, /tjail, /etjail, /etogglejail, /unjail, /eunjail` | `essentials.togglejail` |
| `/top` | `/etop` | `essentials.top` |
| `/tp` | `/tele, /etele, /teleport, /eteleport, /etp, /tp2p, /etp2p` | `essentials.tp` |
| `/tpa` | `/call, /ecall, /etpa, /tpask, /etpask` | `essentials.tpa` |
| `/tpaall` | `/etpaall` | `essentials.tpaall` |
| `/tpaccept` | `/etpaccept, /tpyes, /etpyes` | `essentials.tpaccept` |
| `/tpahere` | `/etpahere` | `essentials.tpahere` |
| `/tpall` | `/etpall` | `essentials.tpall` |
| `/tpauto` | `/etpauto` | `essentials.tpauto` |
| `/tpacancel` | `/etpacancel` | `essentials.tpacancel` |
| `/tpdeny` | `/etpdeny, /tpno, /etpno` | `essentials.tpdeny` |
| `/tphere` | `/s, /etphere` | `essentials.tphere` |
| `/tpo` | `/etpo` | `essentials.tpo` |
| `/tpohere` | `/etpohere` | `essentials.tpohere` |
| `/tppos` | `/etppos` | `essentials.tppos` |
| `/tpr` | `/etpr, /tprandom, /etprandom` | `essentials.tpr` |
| `/tptoggle` | `/etptoggle` | `essentials.tptoggle` |
| `/tree` | `/etree` | `essentials.tree` |
| `/unban` | `/pardon, /eunban, /epardon` | `essentials.unban` |
| `/unbanip` | `/eunbanip, /pardonip, /epardonip` | `essentials.unbanip` |
| `/unlimited` | `/eunlimited, /ul, /unl, /eul, /eunl` | `essentials.unlimited` |
| `/vanish` | `/v, /ev, /evanish` | `essentials.vanish` |
| `/warp` | `/ewarp, /warps, /ewarps` | `essentials.warp` |
| `/warpinfo` | `/ewarpinfo` | `essentials.warpinfo` |
| `/weather` | `/rain, /erain, /sky, /esky, /storm, /estorm, /sun, /esun, /eweather` | `essentials.weather` |
| `/whois` | `/ewhois` | `essentials.whois` |
| `/workbench` | `/craft, /ecraft, /wb, /ewb, /wbench, /ewbench, /eworkbench` | `essentials.workbench` |
| `/world` | `/eworld` | `essentials.world` |
| `/worth` | `/eprice, /price, /eworth` | `essentials.worth` |

### EcoCore administration

Use the base permission above together with the action permission where both apply.

| Usage | Action permission | Purpose |
| --- | --- | --- |
| `/ecocore wiki [topic]` | Public | Read the in-game guide. |
| `/ecocore status` | `ecocore.admin` | Check integrations, ranks and history storage. |
| `/ecocore reload` | `ecocore.reload` | Apply settings. |
| `/ecocore ranks` | `ecocore.ranks` | List or change home limits and cooldowns. |
| `/ecocore rank <group> <homes> <cooldown-seconds>` | `ecocore.ranks` | List or change home limits and cooldowns. |
| `/ecocore unrank <group>` | `ecocore.ranks` | List or change home limits and cooldowns. |
| `/ecocore limit <group> <homes>` | `ecocore.ranks` | List or change home limits and cooldowns. |
| `/ecocore cooldown <group> <seconds>` | `ecocore.ranks` | List or change home limits and cooldowns. |
| `/ecocore resetcooldown <online-player>` | `ecocore.ranks` | List or change home limits and cooldowns. |
| `/ecocore history <pay\|home> <player> [page]` | `ecocore.history.others` | Inspect another player’s activity. |
| `/ecocore paystats <player> [today\|7d\|30d\|all]` | `ecocore.history.others` | Inspect another player’s activity. |
| `/ecocore editor [file]` | `ecocore.editor` | Review, stage, confirm or discard a change. |
| `/ecocore set <file> <key> <value>` | `ecocore.editor` | Review, stage, confirm or discard a change. |
| `/ecocore confirm` | `ecocore.editor` | Review, stage, confirm or discard a change. |
| `/ecocore cancel` | `ecocore.editor` | Review, stage, confirm or discard a change. |

## Permissions

In [plugin.yml](src/main/resources/plugin.yml), `true` grants a node by default, `op` grants it to operators and `false` requires an explicit or inherited grant. An omitted default is marked `op (implicit)`. Child-only entries appear in a parent rule without a separate declaration. Runtime entries are checked in code without a separate descriptor default.

Replace angle-bracketed fields with the actual name or value. A literal asterisk indicates a wildcard node.

| Node or pattern | Default or source | Purpose |
| --- | --- | --- |
| `essentials.*` | `op` | Give players with op everything by default Includes essentials.gamemode.*. |
| `essentials.afk` | op (implicit) | Allows access to the /afk command |
| `essentials.afk.message` | op (implicit) | Allows the player to set a custom AFK message |
| `essentials.afk.others` | op (implicit) | Allows the player to set another player's AFK status |
| `essentials.afk.auto` | `false` | Players with this permission will be set to afk after a period of inaction as defined in the config file |
| `essentials.afk.kickexempt` | op (implicit) | Players with this permission will not be kicked for being AFK |
| `essentials.antioch` | op (implicit) | Allows access to the /antioch command |
| `essentials.back` | op (implicit) | Allows access to the /back command |
| `essentials.back.others` | op (implicit) | Allows access to the /back command for other players |
| `essentials.back.ondeath` | `false` | Players with this permission will have back location stored during death |
| `essentials.back.onteleport` | `true` | Players with this permission will have back location stored during any teleportation |
| `essentials.back.into.<world>` | op (implicit) | Allows the player to use the /back command to travel to a specific world |
| `essentials.backup` | op (implicit) | Allows access to the /backup command |
| `essentials.balance` | op (implicit) | Allows access to the /balance command |
| `essentials.balance.others` | op (implicit) | Allows view other players balance with the /balance command |
| `essentials.balancetop` | op (implicit) | Allows access to the /balancetop command |
| `essentials.balancetop.force` | op (implicit) | Allows access to force refresh the balancetop list |
| `essentials.balancetop.exclude` | `false` | Players with this permission are excluded from the balancetop |
| `essentials.ban` | op (implicit) | Allows access to the /ban command |
| `essentials.ban.notify` | op (implicit) | Allows the bearer to be notified when a player is banned |
| `essentials.ban.exempt` | `false` | Prevent a specified group or player from being banned |
| `essentials.ban.offline` | op (implicit) | Allows access to the /ban command for offline players, which may in turn by used to ban exempt players who are offline |
| `essentials.banip` | op (implicit) | Allows access to the /banip command |
| `essentials.banip.notify` | op (implicit) | Allows the bearer to be notified when a player is banned |
| `essentials.unban` | op (implicit) | Allows access to the /unban command |
| `essentials.unbanip` | op (implicit) | Allows access to the /unbanip command |
| `essentials.bigtree` | op (implicit) | Allows access to the /bigtree command |
| `essentials.book` | op (implicit) | Allows access to the /book command |
| `essentials.book.author` | op (implicit) | Allows access to edit book authors with the /book command |
| `essentials.book.others` | op (implicit) | Allows access to edit other players books with the /book command |
| `essentials.book.title` | op (implicit) | Allows access to edit book titles with the /book command |
| `essentials.bottom` | op (implicit) | Allows access to the /bottom command |
| `essentials.break` | op (implicit) | Allows access to the /break command |
| `essentials.break.bedrock` | op (implicit) | Allows access to the /break command for bedrock |
| `essentials.broadcast` | op (implicit) | Allows access to the /broadcast command |
| `essentials.broadcastworld` | op (implicit) | Allows access to the /broadcastworld command |
| `essentials.burn` | op (implicit) | Allows access to the /burn command |
| `essentials.chat.ignoreexempt` | `false` | Someone with this permission will not be ignored, even if they are on another persons ignore list |
| `essentials.chat.spy` | op (implicit) | Allows the bearers to see all local chat messages, regardless of their proximity to the sender |
| `essentials.chat.spy.exempt` | op (implicit) | Allows the bearer to be exempt from the local chat spy permission |
| `essentials.clearinventory` | op (implicit) | Allows access to the /clearinventory command |
| `essentials.clearinventory.all` | op (implicit) | Allows access to clear the inventory of all players with the /clearinventory command |
| `essentials.clearinventory.others` | op (implicit) | Allows access to clear the inventory of other players with the /clearinventory command |
| `essentials.clearinventoryconfirmtoggle` | op (implicit) | Allows access to the /clearinventoryconfirmtoggle command |
| `essentials.commandcooldowns.bypass` | op (implicit) | Allows the bypassing of all command cooldowns |
| `essentials.commandcooldowns.bypass.<commandname>` | op (implicit) | Allows the bypassing of the cooldown for a specific command |
| `essentials.compass` | op (implicit) | Allows access to the /compass command |
| `essentials.condense` | op (implicit) | Allows access to the /condense command |
| `essentials.createkit` | op (implicit) | Allows access to the /createkit command |
| `essentials.delkit` | op (implicit) | Allows access to the /delkit command |
| `essentials.kitreset` | op (implicit) | Allows access to the /kitreset command |
| `essentials.kitreset.others` | op (implicit) | Allows access to reset other players kits with the /kitreset command |
| `essentials.customtext` | op (implicit) | Allows access to the /customtext command and all aliases |
| `essentials.delwarp` | op (implicit) | Allows access to the /delwarp command |
| `essentials.depth` | op (implicit) | Allows access to the /depth command |
| `essentials.disposal` | op (implicit) | Allows access to the /disposal command |
| `essentials.eco` | op (implicit) | Allows access to the /eco command |
| `essentials.eco.loan` | op (implicit) | Allows the bearer to possess a negative balance |
| `essentials.enchant` | op (implicit) | Allows access to the /enchant command |
| `essentials.enchantments.allowunsafe` | op (implicit) | Allows the bearer to enchant items with unsafe enchantments |
| `essentials.enchantments.<enchantment>` | op (implicit) | Allows the bearer to use a specific enchantment with the /enchant command |
| `essentials.enderchest` | `false` | Allows access to the /enderchest command |
| `essentials.enderchest.modify` | `op` | Allows the bearer to modify other players enderchests |
| `essentials.enderchest.others` | `op` | Allows access to the /enderchest command for other players |
| `essentials.essentials` | op (implicit) | Allows access to the /essentials command |
| `essentials.updatecheck` | op (implicit) | The bearer will be notified of updates to EssentialsX |
| `essentials.exp` | op (implicit) | Allows access to the /exp command |
| `essentials.exp.give` | op (implicit) | Allows the bearer to give experience to themselves |
| `essentials.exp.give.others` | op (implicit) | Allows the bearer to give experience to other players |
| `essentials.exp.others` | op (implicit) | Allows the bearer to view other players experience |
| `essentials.exp.set` | op (implicit) | Allows the bearer to set experience for themselves |
| `essentials.exp.set.others` | op (implicit) | Allows the bearer to set experience for other players |
| `essentials.ext` | op (implicit) | Allows access to the /ext command |
| `essentials.ext.others` | op (implicit) | Allows access to the /ext command for other players |
| `essentials.feed` | op (implicit) | Allows access to the /feed command |
| `essentials.feed.others` | op (implicit) | Allows access to the /feed command for other players |
| `essentials.fireball` | op (implicit) | Allows access to the /fireball command. Additional permissions are required for each type of fireball. |
| `essentials.fireball.fireball` | op (implicit) | Allows access to use the fireball in the /fireball command |
| `essentials.fireball.small` | op (implicit) | Allows access to use the small fireball in the /fireball command |
| `essentials.fireball.large` | op (implicit) | Allows access to use the large fireball in the /fireball command |
| `essentials.fireball.arrow` | op (implicit) | Allows access to use the arrows in the /fireball command |
| `essentials.fireball.dragon` | op (implicit) | Allows access to use the dragon in the /fireball command |
| `essentials.fireball.splashpotion` | op (implicit) | Allows access to use the splash potion in the /fireball command |
| `essentials.fireball.lingeringpotion` | op (implicit) | Allows access to use the lingering potion in the /fireball command |
| `essentials.fireball.trident` | op (implicit) | Allows access to use the trident in the /fireball command |
| `essentials.fireball.skull` | op (implicit) | Allows access to use the skull in the /fireball command |
| `essentials.fireball.egg` | op (implicit) | Allows access to use the egg in the /fireball command |
| `essentials.fireball.snowball` | op (implicit) | Allows access to use the snowball in the /fireball command |
| `essentials.firework` | op (implicit) | Allows access to the /firework command |
| `essentials.firework.fire` | op (implicit) | Allows the bearer to use the firework command to launch a copy of the firework in hand |
| `essentials.firework.multiple` | op (implicit) | Allows the bearer to use the firework command to launch multiple fireworks |
| `essentials.fly` | op (implicit) | Allows access to the /fly command |
| `essentials.fly.safelogin` | op (implicit) | Bearers of this permission will be put into fly mode if they log in while in the air |
| `essentials.fly.others` | op (implicit) | Allows access to the /fly command for other players |
| `essentials.gamemode` | op (implicit) | Allows access to the /gamemode command |
| `essentials.gamemode.all` | op (implicit) | Allows access to all gamemodes with the /gamemode command |
| `essentials.gamemode.others` | op (implicit) | Allows access to the /gamemode command for other players |
| `essentials.gamemode.survival` | op (implicit) | Allows access to the survival gamemode with the /gamemode command |
| `essentials.gamemode.creative` | op (implicit) | Allows access to the creative gamemode with the /gamemode command |
| `essentials.gamemode.adventure` | op (implicit) | Allows access to the adventure gamemode with the /gamemode command |
| `essentials.gamemode.spectator` | op (implicit) | Allows access to the spectator gamemode with the /gamemode command |
| `essentials.gamemode.*` | `op` | Allows access to all gamemodes with the /gamemode command Includes essentials.gamemode, essentials.gamemode.others, essentials.gamemode.all. |
| `essentials.gc` | op (implicit) | Allows access to the /gc command |
| `essentials.getpos` | op (implicit) | Allows access to the /getpos command |
| `essentials.getpos.others` | op (implicit) | Allows access to the /getpos command for other players |
| `essentials.give` | op (implicit) | Allows access to the /give command |
| `essentials.give.item-all` | op (implicit) | Allows access to the /give command for all items when permission-based-item-spawn is enabled |
| `essentials.give.item-<item-name>` | op (implicit) | Allows access to the /give command for a specific item when permission-based-item-spawn is enabled |
| `essentials.god` | op (implicit) | Allows access to the /god command |
| `essentials.god.others` | op (implicit) | Allows access to the /god command for other players |
| `essentials.god.pvp` | op (implicit) | Allows the bearer to attack players while in god mode |
| `essentials.hat` | op (implicit) | Allows access to the /hat command |
| `essentials.hat.prevent-type.<item-name>` | op (implicit) | Prevents the player from using the /hat command with the specified item |
| `essentials.hat.ignore-binding` | op (implicit) | Allows the bearer to use the /hat command when they have equipped an item with curse of binding |
| `essentials.heal` | op (implicit) | Allows access to the /heal command |
| `essentials.heal.others` | op (implicit) | Allows access to the /heal command for other players |
| `essentials.help` | op (implicit) | Allows access to the /help command |
| `essentials.help.<plugin-name>` | op (implicit) | Allows access to the /help command for a specific plugin |
| `essentials.helpop` | op (implicit) | Allows access to the /helpop command |
| `essentials.helpop.receive` | op (implicit) | Allows the bearer to receive helpop messages |
| `essentials.kill` | op (implicit) | Allows access to the /kill command |
| `essentials.kill.exempt` | op (implicit) | Prevents the player from being killed by /kill |
| `essentials.kill.force` | op (implicit) | Allows the bearer to be killed by /kill even if their death is canceled |
| `essentials.suicide` | op (implicit) | Allows access to the /suicide command for multiple players |
| `essentials.home` | op (implicit) | Allows access to the /home command |
| `essentials.home.compass` | `false` | Point the player's compass at their first home. compass-towards-home-perm needs to be enabled in the configuration. |
| `essentials.home.others` | op (implicit) | Allows access to teleport to other players homes with the /home command |
| `essentials.home.bed` | op (implicit) | Allows access to the /home command for beds |
| `essentials.ice` | op (implicit) | Allows access to the /ice command |
| `essentials.ice.others` | op (implicit) | Allows access to the /ice command for other players |
| `essentials.ignore` | op (implicit) | Allows access to the /ignore command |
| `essentials.info` | op (implicit) | Allows access to the /info command |
| `essentials.invsee` | op (implicit) | Allows access to the /invsee command |
| `essentials.invsee.equip` | op (implicit) | Allows access to view items in armor slots with the /invsee command |
| `essentials.invsee.modify` | op (implicit) | Allows access to modify items in other players inventories with the /invsee command |
| `essentials.invsee.preventmodify` | `false` | Prevents other players from modifying the players inventory. |
| `essentials.item` | op (implicit) | Allows access to the /item command |
| `essentials.itemspawn.exempt` | op (implicit) | Allows the bearer to spawn items in the item blacklist |
| `essentials.itemspawn.meta-chapter-<chapter>` | op (implicit) | Allows the bearer to spawn specific books only, from book.txt. with the /give command. |
| `essentials.itemspawn.meta-author` | op (implicit) | Allows the bearer to spawn items with author metadata |
| `essentials.itemspawn.meta-book` | op (implicit) | Allows the bearer to spawn items with pre-filled content from book.txt |
| `essentials.itemspawn.meta-firework` | op (implicit) | Allows the bearer to spawn items with firework metadata |
| `essentials.itemspawn.meta-head` | op (implicit) | Allows the bearer to spawn items with head metadata |
| `essentials.itemspawn.meta-lore` | op (implicit) | Allows the bearer to spawn items with lore metadata |
| `essentials.itemspawn.meta-title` | op (implicit) | Allows the bearer to spawn items with title metadata |
| `essentials.itemlore` | op (implicit) | Allows access to the /itemlore command |
| `essentials.itemdb` | op (implicit) | Allows access to the /itemdb command |
| `essentials.itemname` | op (implicit) | Allows access to the /itemname command |
| `essentials.itemname.format` | op (implicit) | Allows access to the /itemname command with formatting text |
| `essentials.itemname.magic` | op (implicit) | Allows access to the /itemname command with magic text |
| `essentials.itemname.color` | op (implicit) | Allows access to the /itemname command with color text |
| `essentials.itemname.rgb` | op (implicit) | Allows access to the /itemname command with RGB text |
| `essentials.itemname.prevent-type.<item-name>` | op (implicit) | Prevents the player from using the /itemname command with the specified item |
| `essentials.jail.exempt` | op (implicit) | Prevent a specified group or player from being jailed |
| `essentials.jail.allow.<command>` | op (implicit) | Allows the bearer to use the specified command while jailed |
| `essentials.jail.notify` | op (implicit) | Allows the bearer to be notified when other players are jailed |
| `essentials.jail.allow-break` | op (implicit) | Allows the bearer to break blocks while jailed |
| `essentials.jail.allow-place` | op (implicit) | Allows the bearer to place blocks while jailed |
| `essentials.jail.allow-block-damage` | op (implicit) | Allows the bearer to damage blocks while jailed |
| `essentials.jail.allow-interact` | op (implicit) | Allows the bearer to interact with blocks while jailed |
| `essentials.jailedplayers` | op (implicit) | Allows access to the /jailedplayers command |
| `essentials.jails` | op (implicit) | Allows access to the /jails command |
| `essentials.deljail` | op (implicit) | Allows access to the /deljail command |
| `essentials.jump` | op (implicit) | Allows access to the /jump command |
| `essentials.jump.lock` | op (implicit) | Allows access to the /jump lock command |
| `essentials.keepxp` | `false` | Allows the user to keep their exp on death, instead of dropping it. |
| `essentials.joinfullserver` | op (implicit) | Allows the to join the server even if it is full |
| `essentials.whitelist.bypass` | op (implicit) | Allows a player to join the server even if they are not whitelisted. |
| `essentials.kick` | op (implicit) | Allows access to the /kick command |
| `essentials.kick.exempt` | `false` | Prevents the player from being kicked. |
| `essentials.kick.notify` | op (implicit) | Allows the bearer to be notified when other players are kicked |
| `essentials.kickall` | op (implicit) | Allows access to the /kickall command |
| `essentials.kickall.exempt` | op (implicit) | Prevents the player from being kicked by /kickall |
| `essentials.kit` | op (implicit) | Allows access to the /kit command |
| `essentials.kit.exemptdelay` | `false` | Exempts you from the kit delay feature, this affects signs as well as command. |
| `essentials.kit.others` | op (implicit) | Allows access to the /kit command for other players |
| `essentials.kits.*` | op (implicit) | Allows access to all kits |
| `essentials.kits.<kit-name>` | op (implicit) | Allows access to a specific kit |
| `essentials.kittycannon` | op (implicit) | Allows access to the /kittycannon command |
| `essentials.beezooka` | op (implicit) | Allows access to the /beezooka command |
| `essentials.lightning` | op (implicit) | Allows access to the /lightning command |
| `essentials.lightning.others` | op (implicit) | Allows access to the /lightning command for other players |
| `essentials.list` | op (implicit) | Allows access to the /list command |
| `essentials.list.hidden` | op (implicit) | Allow access to view hidden players in the /list command |
| `essentials.mail` | op (implicit) | Allows access to the /mail command |
| `essentials.mail.send` | op (implicit) | Allows access to send mail with the /mail command |
| `essentials.mail.sendall` | op (implicit) | Allows access to send mail to all players with the /mail command |
| `essentials.mail.sendtemp` | op (implicit) | Allows access to send temporary mail with the /mail command |
| `essentials.mail.clear.others` | op (implicit) | Allows access to clear other players mail with the /mail command |
| `essentials.mail.clearall` | op (implicit) | Allows access to clear all mail with the /mail command |
| `essentials.me` | op (implicit) | Allows access to the /me command |
| `essentials.more` | op (implicit) | Allows access to the /more command |
| `essentials.motd` | op (implicit) | Allows access to the /motd command |
| `essentials.msg` | op (implicit) | Allows access to the /msg command |
| `essentials.msg.format` | op (implicit) | Allows access to the /msg command with formatting text |
| `essentials.msg.magic` | op (implicit) | Allows access to the /msg command with magic text |
| `essentials.msg.color` | op (implicit) | Allows access to the /msg command with color text |
| `essentials.msg.rgb` | op (implicit) | Allows access to the /msg command with RGB text |
| `essentials.msg.url` | op (implicit) | Allows access to send URLs in the /msg command |
| `essentials.msg.multiple` | op (implicit) | Allows access to send messages to multiple players with the /msg command |
| `essentials.msgtoggle` | op (implicit) | Allows access to the /msgtoggle command |
| `essentials.msgtoggle.others` | op (implicit) | Allows access to the /msgtoggle command for other players |
| `essentials.msgtoggle.bypass` | op (implicit) | Allows the bearer to bypass the msgtoggle setting for other players |
| `essentials.mute` | op (implicit) | Allows access to the /mute command |
| `essentials.mute.notify` | op (implicit) | Allows the bearer to be notified when other players are muted |
| `essentials.mute.exempt` | `false` | Prevent a specified group or player from being muted |
| `essentials.mute.unlimited` | op (implicit) | Allows the bearer to override the max-mute-time setting |
| `essentials.mute.offline` | op (implicit) | Allows access to mute offline players |
| `essentials.near` | op (implicit) | Allows access to the /near command |
| `essentials.near.maxexempt` | op (implicit) | Allows the bearer to bypass the radius limit for the /near command |
| `essentials.near.others` | op (implicit) | Allows access to the /near command for other players |
| `essentials.near.exclude` | `false` | If the player should be excluded from near lookups. |
| `essentials.nick` | op (implicit) | Allows access to the /nick command |
| `essentials.nick.color` | op (implicit) | Allows access to the /nick command with color text |
| `essentials.nick.format` | op (implicit) | Allows access to the /nick command with formatting text |
| `essentials.nick.magic` | op (implicit) | Allows access to the /nick command with magic text |
| `essentials.nick.rgb` | op (implicit) | Allows access to the /nick command with RGB text |
| `essentials.nick.others` | op (implicit) | Allows access to the /nick command for other players |
| `essentials.nick.blacklist.bypass` | op (implicit) | Allows the bearer to bypass the nickname blacklist |
| `essentials.nick.changecolors` | op (implicit) | Allows the bearer to change **only** the color of their nickname |
| `essentials.nick.allowunsafe` | `false` | If a player has this, they can set their username to any value. Use with caution, as this has the potential to break userdata files. |
| `essentials.nick.hideprefix` | `false` | Players with this permission will not have the nickname prefix applied to them |
| `essentials.nocommandcost.all` | op (implicit) | Allows the bearer to use all commands without cost |
| `essentials.nocommandcost.<command>` | op (implicit) | Allows the bearer to use the specified command without cost |
| `essentials.nuke` | op (implicit) | Allows access to the /nuke command |
| `essentials.oversizedstacks` | op (implicit) | Allows the bearer to spawn oversized stacks |
| `essentials.pay` | op (implicit) | Allows access to the /pay command |
| `essentials.pay.multiple` | op (implicit) | Allows access to pay multiple players with the /pay command |
| `essentials.pay.offline` | op (implicit) | Allows access to pay offline players with the /pay command |
| `essentials.payconfirmtoggle` | op (implicit) | Allows access to the /payconfirmtoggle command |
| `essentials.paytoggle` | op (implicit) | Allows access to the /paytoggle command |
| `essentials.ping` | op (implicit) | Allows access to the /ping command |
| `essentials.potion` | op (implicit) | Allows access to the /potion command |
| `essentials.potion.<potion-type>` | op (implicit) | Allows access to the /potion command for a specific potion type |
| `essentials.potion.apply` | op (implicit) | Allows access to the /potion apply command |
| `essentials.powertool` | op (implicit) | Allows access to the /powertool command |
| `essentials.powertool.append` | op (implicit) | Allows access to add multiple commands to a powertool |
| `essentials.powertoollist` | op (implicit) | Allows access to the /powertoollist command |
| `essentials.powertooltoggle` | op (implicit) | Allows access to the /powertooltoggle command |
| `essentials.ptime` | op (implicit) | Allows access to the /ptime command |
| `essentials.ptime.others` | op (implicit) | Allows access to the /ptime command for other players |
| `essentials.pvpdelay.exempt` | op (implicit) | Allows the bearer to bypass the pvp delay setting |
| `essentials.pweather` | op (implicit) | Allows access to the /pweather command |
| `essentials.pweather.others` | op (implicit) | Allows access to the /pweather command for other players |
| `essentials.rtoggle` | op (implicit) | Allows access to the /rtoggle command |
| `essentials.realname` | op (implicit) | Allows access to the /realname command |
| `essentials.recipe` | op (implicit) | Allows access to the /recipe command |
| `essentials.remove` | op (implicit) | Allows access to the /remove command |
| `essentials.repair` | op (implicit) | Allows access to the /repair command |
| `essentials.repair.all` | op (implicit) | Allows access to the /repair all command |
| `essentials.repair.armor` | op (implicit) | Allows access to the /repair armor command |
| `essentials.repair.enchanted` | op (implicit) | Allows access to use the /repair command on enchanted items |
| `essentials.rest` | op (implicit) | Allows access to the /rest command |
| `essentials.rest.others` | op (implicit) | Allows access to the /rest command for other players |
| `essentials.rules` | op (implicit) | Allows access to the /rules command |
| `essentials.seen` | op (implicit) | Allows access to the /seen command |
| `essentials.seen.banreason` | op (implicit) | Allows access to the /seen command with ban reason |
| `essentials.seen.ip` | op (implicit) | Allows access to the /seen command with IP address |
| `essentials.seen.location` | op (implicit) | Allows access to the /seen command with location |
| `essentials.seen.uuid` | op (implicit) | Allows access to the /seen command with UUID |
| `essentials.seen.firstlogin` | op (implicit) | Allows access to the /seen command with first login time |
| `essentials.seen.whitelist` | op (implicit) | Allows access to the /seen command with whitelist status |
| `essentials.seen.ipsearch` | op (implicit) | Allows access to use IP addresses with the /seen command |
| `essentials.seen.alts` | op (implicit) | Allows access to the /seen command with alts |
| `essentials.seen.extra` | op (implicit) | Allows access to the /seen command with extra information Includes essentials.seen.ip, essentials.seen.location, essentials.seen.uuid, essentials.seen.firstlogin, essentials.seen.whitelist. |
| `essentials.sell` | op (implicit) | Allows access to the /sell command |
| `essentials.sell.bulk` | op (implicit) | Allows access to bulk sell items with the /sell command |
| `essentials.sell.hand` | op (implicit) | Allows access to sell the item in hand with the /sell command |
| `essentials.sethome` | op (implicit) | Allows access to the /sethome command |
| `essentials.renamehome` | op (implicit) | Allows access to the /renamehome command |
| `essentials.renamehome.others` | op (implicit) | Allows access to rename other players homes with the /renamehome command |
| `essentials.sethome.bed` | `false` | Allows the player to right click a bed during daytime to update their 'bed' home. |
| `essentials.sethome.multiple` | op (implicit) | Allows access to set multiple homes with the /sethome command |
| `essentials.sethome.multiple.<set name>` | op (implicit) | Raises the limit of homes to a specific number defined in the config |
| `essentials.sethome.multiple.unlimited` | op (implicit) | Allows access to set unlimited homes with the /sethome command |
| `essentials.sethome.others` | op (implicit) | Allows access to set other players homes with the /sethome command |
| `essentials.delhome` | op (implicit) | Allows access to the /delhome command |
| `essentials.delhome.others` | op (implicit) | Allows access to delete other players homes with the /delhome command |
| `essentials.setjail` | op (implicit) | Allows access to the /setjail command |
| `essentials.setwarp` | op (implicit) | Allows access to the /setwarp command |
| `essentials.setworth` | op (implicit) | Allows access to the /setworth command |
| `essentials.showkit` | op (implicit) | Allows access to the /showkit command |
| `essentials.signs.enchant.allowunsafe` | op (implicit) | Allows the bearer to create and use unsafe enchantment signs |
| `essentials.signs.protection.override` | op (implicit) | Allows the bearer to break signs created by other players |
| `essentials.signs.trade.override` | op (implicit) | Allows the bearer to break trade signs created by other players |
| `essentials.signs.trade.override.collect` | op (implicit) | Allows the bearer to collect items from trade signs created by other players |
| `essentials.silentjoin` | `false` | Allow to join silently |
| `essentials.silentjoin.vanish` | `false` | Allow to join silently, and get put in vanish mode |
| `essentials.silentquit` | `false` | Suppress leave/quit messages for users with this permission. |
| `essentials.skull` | op (implicit) | Allows access to the /skull command |
| `essentials.skull.modify` | op (implicit) | Allows access to modify other players skulls with the /skull command |
| `essentials.skull.others` | op (implicit) | Allows access to creating other players skulls with the /skull command |
| `essentials.skull.spawn` | op (implicit) | Allows access to spawn a skull with the /skull command |
| `essentials.sleepingignored` | op (implicit) | Allows the bearer to not be required to sleep to skip the night |
| `essentials.socialspy` | op (implicit) | Allows access to the /socialspy command |
| `essentials.socialspy.others` | op (implicit) | Allows access to the /socialspy command for other players |
| `essentials.spawner` | op (implicit) | Allows access to the /spawner command |
| `essentials.spawner.delay` | op (implicit) | Allows access to set the delay of a spawner with the /spawner command |
| `essentials.spawner.*` | op (implicit) | Allows access to set the type of a spawner with the /spawner command to all types |
| `essentials.spawner.<mob-type>` | op (implicit) | Allows access to set the type of a spawner with the /spawner command to a specific type |
| `essentials.spawnerconvert.*` | op (implicit) | Allows the bearer to place spawners of any type |
| `essentials.spawnerconvert.<mob-type>` | op (implicit) | Allows the bearer to place spawners of a specific type |
| `essentials.spawnmob` | op (implicit) | Allows access to the /spawnmob command |
| `essentials.spawnmob.stack` | op (implicit) | Allows access to spawn mobs in stacks with the /spawnmob command |
| `essentials.spawnmob.*` | op (implicit) | Allows access to spawn all mobs with the /spawnmob command |
| `essentials.spawnmob.<mob-type>` | op (implicit) | Allows access to spawn a specific mob with the /spawnmob command |
| `essentials.speed` | op (implicit) | Allows access to the /speed command |
| `essentials.speed.others` | op (implicit) | Allows access to the /speed command for other players |
| `essentials.speed.fly` | op (implicit) | Allows access to the /speed command for fly speed |
| `essentials.speed.walk` | op (implicit) | Allows access to the /speed command for walk speed |
| `essentials.speed.bypass` | op (implicit) | Allows the bearer to bypass the speed limit set in the config |
| `essentials.sudo` | op (implicit) | Allows access to the /sudo command |
| `essentials.sudo.exempt` | `false` | Prevents the player from being sudo'ed by another user |
| `essentials.sudo.multiple` | op (implicit) | Allows access to the /sudo command for multiple players |
| `essentials.teleport.timer.bypass` | op (implicit) | Allows the bearer to bypass the teleport delay |
| `essentials.teleport.timer.move` | op (implicit) | Allows the bearer to move while waiting for a teleport |
| `essentials.tempban` | op (implicit) | Allows access to the /tempban command |
| `essentials.tempban.exempt` | `false` | Prevent a specified group or player from being tempbanned |
| `essentials.tempban.offline` | op (implicit) | Allows access to tempban offline players |
| `essentials.tempban.unlimited` | op (implicit) | Allows the bearer to override the max-tempban-time setting |
| `essentials.tempbanip` | op (implicit) | Allows access to the /tempbanip command |
| `essentials.thunder` | op (implicit) | Allows access to the /thunder command |
| `essentials.time` | op (implicit) | Allows access to the /time command |
| `essentials.time.set` | op (implicit) | Allows access to set the time with the /time command |
| `essentials.time.world.all` | op (implicit) | Allows access to set the time for all worlds with the /time command |
| `essentials.togglejail` | op (implicit) | Allows access to the /togglejail command |
| `essentials.togglejail.offline` | op (implicit) | Allows access to the /togglejail command for offline players |
| `essentials.top` | op (implicit) | Allows access to the /top command |
| `essentials.tp` | op (implicit) | Allows access to the /tp command |
| `essentials.tpauto` | op (implicit) | Allows access to the /tpauto command |
| `essentials.tpauto.others` | op (implicit) | Allows access to the /tpauto command for other players |
| `essentials.tp.others` | op (implicit) | Allows access to teleporting to other users with the /tp command |
| `essentials.tp.position` | op (implicit) | Allows access to teleporting to a position with the /tp command |
| `essentials.tpoffline` | op (implicit) | Allows access to the /tpoffline command |
| `essentials.tpa` | op (implicit) | Allows access to the /tpa command |
| `essentials.tpaall` | op (implicit) | Allows access to the /tpaall command |
| `essentials.tpacancel` | op (implicit) | Allows access to the /tpaccept command |
| `essentials.tpaccept` | op (implicit) | Allows access to the /tpaccept command |
| `essentials.tpahere` | op (implicit) | Allows access to the /tpahere command |
| `essentials.tpall` | op (implicit) | Allows access to the /tpall command |
| `essentials.tpdeny` | op (implicit) | Allows access to the /tpdeny command |
| `essentials.tphere` | op (implicit) | Allows access to the /tphere command |
| `essentials.tpo` | op (implicit) | Allows access to the /tpo command |
| `essentials.tpohere` | op (implicit) | Allows access to the /tpohere command |
| `essentials.tppos` | op (implicit) | Allows access to the /tppos command |
| `essentials.tptoggle` | op (implicit) | Allows access to the /tptoggle command |
| `essentials.tptoggle.others` | op (implicit) | Allows access to the /tptoggle command for other players |
| `essentials.tpr` | op (implicit) | Allows access to the /tpr command |
| `essentials.settpr` | op (implicit) | Allows access to the /settpr command |
| `essentials.tree` | op (implicit) | Allows access to the /tree command |
| `essentials.unlimited` | op (implicit) | Allows access to the /unlimited command |
| `essentials.unlimited.item-all` | op (implicit) | Allows access to the /unlimited command for all items when permission-based-item-spawn is enabled |
| `essentials.unlimited.item-<item-name>` | op (implicit) | Allows access to the /unlimited command for a specific item when permission-based-item-spawn is enabled |
| `essentials.unlimited.item-bucket` | op (implicit) | Allows access to the /unlimited command for buckets of water and lava |
| `essentials.unlimited.others` | op (implicit) | Allows access to the /unlimited command for other players |
| `essentials.vanish` | op (implicit) | Allows access to the /vanish command |
| `essentials.vanish.others` | op (implicit) | Allows access to the /vanish command for other players |
| `essentials.vanish.pvp` | op (implicit) | Allows the bearer to attack players while in vanish mode |
| `essentials.vanish.see` | op (implicit) | Allows the bearer to see other players in vanish mode |
| `essentials.vanish.effect` | op (implicit) | Applies invisibility effects to the player when they are in vanish mode |
| `essentials.vanish.interact` | op (implicit) | Allows the bearer to interact with players in vanish mode |
| `essentials.vanish.pickup` | `false` | Allows the bearer to pick up items while in vanish mode |
| `essentials.version` | op (implicit) | Allows access to the /version command |
| `essentials.warp` | op (implicit) | Allows access to the /warp command |
| `essentials.warp.overwrite.*` | op (implicit) | Allows the bearer to overwrite all warps |
| `essentials.warp.overwrite.<warp-name>` | op (implicit) | Allows the bearer to overwrite a specific warp |
| `essentials.warp.list` | op (implicit) | Allows access to the /warp list command |
| `essentials.warp.others` | op (implicit) | Allows access to the /warp command for other players |
| `essentials.warpinfo` | op (implicit) | Allows access to the /warpinfo command |
| `essentials.weather` | op (implicit) | Allows access to the /weather command |
| `essentials.whois` | op (implicit) | Allows access to the /whois command |
| `essentials.whois.ip` | op (implicit) | Allows access to the /whois command with IP address |
| `essentials.workbench` | op (implicit) | Allows access to the /workbench command |
| `essentials.anvil` | op (implicit) | Allows access to the /anvil command |
| `essentials.cartographytable` | op (implicit) | Allows access to the /cartographytable command |
| `essentials.grindstone` | op (implicit) | Allows access to the /grindstone command |
| `essentials.loom` | op (implicit) | Allows access to the /loom command |
| `essentials.stonecutter` | op (implicit) | Allows access to the /stonecutter command |
| `essentials.smithingtable` | op (implicit) | Allows access to the /smithingtable command |
| `essentials.world` | op (implicit) | Allows access to the /world command |
| `essentials.worlds.<world-name>` | op (implicit) | Allows access to the specific world with various commands |
| `essentials.worth` | op (implicit) | Allows access to the /worth command |
| `essentials.signs.break.balance` | op (implicit) | Allows the bearer to break balance signs |
| `essentials.signs.break.buy` | op (implicit) | Allows the bearer to break buy signs |
| `essentials.signs.break.disposal` | op (implicit) | Allows the bearer to break disposal signs |
| `essentials.signs.break.enchant` | op (implicit) | Allows the bearer to break enchant signs |
| `essentials.signs.break.free` | op (implicit) | Allows the bearer to break free signs |
| `essentials.signs.break.gamemode` | op (implicit) | Allows the bearer to break gamemode signs |
| `essentials.signs.break.heal` | op (implicit) | Allows the bearer to break heal signs |
| `essentials.signs.break.info` | op (implicit) | Allows the bearer to break info signs |
| `essentials.signs.break.kit` | op (implicit) | Allows the bearer to break kit signs |
| `essentials.signs.break.mail` | op (implicit) | Allows the bearer to break mail signs |
| `essentials.signs.break.protection` | op (implicit) | Allows the bearer to break protection signs |
| `essentials.signs.break.repair` | op (implicit) | Allows the bearer to break repair signs |
| `essentials.signs.break.sell` | op (implicit) | Allows the bearer to break sell signs |
| `essentials.signs.break.spawnmob` | op (implicit) | Allows the bearer to break spawnmob signs |
| `essentials.signs.break.trade` | op (implicit) | Allows the bearer to break trade signs |
| `essentials.signs.break.time` | op (implicit) | Allows the bearer to break time signs |
| `essentials.signs.break.warp` | op (implicit) | Allows the bearer to break warp signs |
| `essentials.signs.break.weather` | op (implicit) | Allows the bearer to break weather signs |
| `essentials.signs.color` | op (implicit) | Allows the bearer to create and use color signs |
| `essentials.signs.format` | op (implicit) | Allows the bearer to create and use format signs |
| `essentials.signs.magic` | op (implicit) | Allows the bearer to create and use magic signs |
| `essentials.signs.rgb` | op (implicit) | Allows the bearer to create and use RGB signs |
| `essentials.signs.use.balance` | op (implicit) | Allows the bearer to use balance signs |
| `essentials.signs.use.buy` | op (implicit) | Allows the bearer to use buy signs |
| `essentials.signs.use.disposal` | op (implicit) | Allows the bearer to use disposal signs |
| `essentials.signs.use.enchant` | op (implicit) | Allows the bearer to use enchant signs |
| `essentials.signs.use.free` | op (implicit) | Allows the bearer to use free signs |
| `essentials.signs.use.gamemode` | op (implicit) | Allows the bearer to use gamemode signs |
| `essentials.signs.use.heal` | op (implicit) | Allows the bearer to use heal signs |
| `essentials.signs.use.info` | op (implicit) | Allows the bearer to use info signs |
| `essentials.signs.use.kit` | op (implicit) | Allows the bearer to use kit signs |
| `essentials.signs.use.mail` | op (implicit) | Allows the bearer to use mail signs |
| `essentials.signs.use.protection` | op (implicit) | Allows the bearer to use protection signs |
| `essentials.signs.use.repair` | op (implicit) | Allows the bearer to use repair signs |
| `essentials.signs.use.sell` | op (implicit) | Allows the bearer to use sell signs |
| `essentials.signs.use.spawnmob` | op (implicit) | Allows the bearer to use spawnmob signs |
| `essentials.signs.use.trade` | op (implicit) | Allows the bearer to use trade signs |
| `essentials.signs.use.time` | op (implicit) | Allows the bearer to use time signs |
| `essentials.signs.use.warp` | op (implicit) | Allows the bearer to use warp signs |
| `essentials.signs.use.weather` | op (implicit) | Allows the bearer to use weather signs |
| `essentials.signs.create.balance` | op (implicit) | Allows the bearer to create balance signs |
| `essentials.signs.create.buy` | op (implicit) | Allows the bearer to create buy signs |
| `essentials.signs.create.disposal` | op (implicit) | Allows the bearer to create disposal signs |
| `essentials.signs.create.enchant` | op (implicit) | Allows the bearer to create enchant signs |
| `essentials.signs.create.free` | op (implicit) | Allows the bearer to create free signs |
| `essentials.signs.create.gamemode` | op (implicit) | Allows the bearer to create gamemode signs |
| `essentials.signs.create.heal` | op (implicit) | Allows the bearer to create heal signs |
| `essentials.signs.create.info` | op (implicit) | Allows the bearer to create info signs |
| `essentials.signs.create.kit` | op (implicit) | Allows the bearer to create kit signs |
| `essentials.signs.create.mail` | op (implicit) | Allows the bearer to create mail signs |
| `essentials.signs.create.protection` | op (implicit) | Allows the bearer to create protection signs |
| `essentials.signs.create.repair` | op (implicit) | Allows the bearer to create repair signs |
| `essentials.signs.create.sell` | op (implicit) | Allows the bearer to create sell signs |
| `essentials.signs.create.spawnmob` | op (implicit) | Allows the bearer to create spawnmob signs |
| `essentials.signs.create.trade` | op (implicit) | Allows the bearer to create trade signs |
| `essentials.signs.create.time` | op (implicit) | Allows the bearer to create time signs |
| `essentials.signs.create.warp` | op (implicit) | Allows the bearer to create warp signs |
| `essentials.signs.create.weather` | op (implicit) | Allows the bearer to create weather signs |
| `essentials.editsign` | op (implicit) | Allows access to the /editsign command |
| `essentials.editsign.unlimited` | op (implicit) | Allows the bearer to exceed the 15 character limit on signs |
| `essentials.editsign.color` | op (implicit) | Allows the bearer to use color codes on signs |
| `essentials.editsign.format` | op (implicit) | Allows the bearer to use formatting codes on signs |
| `essentials.editsign.magic` | op (implicit) | Allows the bearer to use magic codes on signs |
| `essentials.editsign.rgb` | op (implicit) | Allows the bearer to use RGB codes on signs |
| `essentials.editsign.waxed.exempt` | op (implicit) | Allows the bearer to edit waxed signs |
| `essentials.keepinv` | `false` | Controls whether players keep their inventory on death. |
| `essentials.playtime` | op (implicit) | Allows access to the /playtime command |
| `essentials.playtime.others` | op (implicit) | Allows access to the /playtime command for other players |
| `essentials.teleport.cooldown.bypass.tpa` | `true` | If the player does not have this permission, /tpa will have cooldown even with the parent bypass perm |
| `essentials.teleport.cooldown.bypass.back` | `true` | If the player does not have this permission, /back will have cooldown even with the parent bypass perm |
| `essentials.exempt` | `false` | Parent permission to be exempt from many moderator actions Includes essentials.invsee.preventmodify, essentials.ban.exempt, essentials.kick.exempt, essentials.mute.exempt, essentials.chat.ignoreexempt, essentials.sudo.exempt, essentials.tempban.exempt, essentials.exempt.protect, essentials.editsign.waxed.exempt. |
| `ecocore.admin` | `op` | Manage EcoCore settings, ranks, history and reloads |
| `ecocore.editor` | `op` | View and edit server settings in the EcoCore menu and command editor |
| `ecocore.reload` | `op` | Reload core settings and ecocore.yml |
| `ecocore.ranks` | `op` | Set home limits and cooldowns, remove rules and reset active delays |
| `ecocore.history.others` | `op` | View another player's payment or home activity |
| `ecocore.history.pay` | `true` | View your transfers and administrative balance adjustments |
| `ecocore.history.home` | `true` | View your home changes and successful visits |
| `ecocore.homelimit` | `true` | Check your home count, limit and remaining delay |
| `ecocore.rtp` | `true` | Travel randomly to available destinations |
| `ecocore.bypass` | `false` | Skip random teleport delays |
| `ecocore.home.bypasscooldown` | `false` | Skip the additional rank cooldown for home visits |
| `ecocore.wallet` | `true` | View your wallet with essentials.balance |
| `ecocore.paystats` | `true` | Summarize transfers with ecocore.history.pay |
| `ecocore.homelist` | `true` | Browse your own homes with essentials.home |
| `ecocore.homeinfo` | `true` | Inspect your own home coordinates with essentials.home |
| `ecocore.cooldowns` | `true` | See your EcoCore home and random teleport timers |
| `ecocore.mystats` | `true` | Check your own SMP statistics |
| `ecocore.ecoplaceholders` | `true` | Browse the EcoCore placeholder directory |
| `essentials.exempt.protect` | Child only | Referenced by essentials.exempt with value true. |
| `ecocore.rtp.<dimension>` | Runtime | Access a restricted random teleport destination by its configured alias. |
| `ecocore.rank.<group>` | Runtime | Match a home limit and cooldown rule by group name. |
| `ecocore.homes.<group>` | Runtime | Match a home limit and cooldown rule by group name. |
| `group.<group>` | Runtime | Match a home limit and cooldown rule by group name. |

## Integrations and API

| Service | Role | Details |
| --- | --- | --- |
| `EssentialsX 2.22.0` | Bundled | The plugin registers as Essentials and provides EcoCore. Use one core instance. |
| `Vault` | Optional | Economy compatibility through the bundled EssentialsX core. |
| `LuckPerms` | Optional | Primary groups determine rank rules. |
| `PlaceholderAPI` | Optional | Resolves external tokens and publishes player values. |

The bundled core implements the EssentialsX API. The methods below are EcoCore-specific helpers used by the home commands. The upstream API is maintained separately.

See the [pinned EssentialsX sources](https://github.com/EssentialsX/Essentials/tree/100f575293afff1c2bc8e1468ce1cffc153319fc) for inherited classes and events.

### [`me.nobboy.ecocore.EcoCore`](src/main/java/me/nobboy/ecocore/EcoCore.java)

~~~java
static boolean customLimit(User user);
static int limit(User user);
int cooldown(Player p);
long remaining(Player p);
static boolean beginHome(User user, String home, CompletableFuture<Boolean> result);
~~~

## Placeholders

| Token or pattern | Provider | Value |
| --- | --- | --- |
| `%ecocore_balance%` | PlaceholderAPI | Exact numeric balance without separators or a currency symbol |
| `%ecocore_balance_formatted%` | PlaceholderAPI | Exact balance grouped with commas, without a currency symbol |
| `%ecocore_balance_currency%` | PlaceholderAPI | Balance using the core currency symbol and display format |
| `%ecocore_balance_short%` | PlaceholderAPI | Compact balance with K, M, B, T or Q suffix |
| `%ecocore_balance_fixed%` | PlaceholderAPI | Balance rounded to the configured number of decimal places |
| `%ecocore_balance_floor%` | PlaceholderAPI | Balance rounded down to a whole number |
| `%ecocore_currency_symbol%` | PlaceholderAPI | Currency symbol configured in the core |
| `%ecocore_pay_minimum%` | PlaceholderAPI | Minimum amount allowed by the core payment setting |
| `%ecocore_pay_enabled%` | PlaceholderAPI | Whether the player accepts payments |
| `%ecocore_pay_confirm%` | PlaceholderAPI | Whether the player must confirm outgoing payments |
| `%ecocore_homes%` | PlaceholderAPI | Number of saved homes |
| `%ecocore_home_limit%` | PlaceholderAPI | Effective home limit or unlimited |
| `%ecocore_home_slots%` | PlaceholderAPI | Free home slots or unlimited |
| `%ecocore_home_unlimited%` | PlaceholderAPI | Whether the player can set unlimited homes |
| `%ecocore_home_cooldown%` | PlaceholderAPI | Additional rank delay for home visits, in seconds |
| `%ecocore_home_remaining%` | PlaceholderAPI | Seconds left on the EcoCore home timer |
| `%ecocore_home_pending%` | PlaceholderAPI | Whether an EcoCore home trip is in progress |
| `%ecocore_home_ready%` | PlaceholderAPI | True when the EcoCore home timer is clear and no home trip is pending |
| `%ecocore_rtp_cooldown%` | PlaceholderAPI | Effective delay between random trips, in seconds |
| `%ecocore_rtp_remaining%` | PlaceholderAPI | Seconds left on the random teleport timer |
| `%ecocore_rtp_pending%` | PlaceholderAPI | Whether a random trip is in progress |
| `%ecocore_rtp_ready%` | PlaceholderAPI | True when the random trip timer is clear and no random trip is pending |
| `%ecocore_tpa_enabled%` | PlaceholderAPI | Whether the player accepts teleport requests |
| `%ecocore_tpa_auto%` | PlaceholderAPI | Whether the player automatically accepts teleport requests |
| `%ecocore_group%` | PlaceholderAPI | Primary LuckPerms group, empty when unavailable |
| `%ecocore_player%` | PlaceholderAPI | Minecraft username |
| `%ecocore_afk%` | PlaceholderAPI | Whether Essentials considers the player away |
| `%ecocore_fly_enabled%` | PlaceholderAPI | Whether flight is allowed for this player |
| `%ecocore_flying%` | PlaceholderAPI | Whether the player is currently flying |
| `%ecocore_gamemode%` | PlaceholderAPI | Current game mode in lowercase |
| `%ecocore_world%` | PlaceholderAPI | Current world name |
| `%ecocore_ping%` | PlaceholderAPI | Connection latency in milliseconds |
| `%ecocore_health%` | PlaceholderAPI | Current health points, without absorption |
| `%ecocore_max_health%` | PlaceholderAPI | Maximum health points including modifiers |
| `%ecocore_food%` | PlaceholderAPI | Food level in hunger points |
| `%ecocore_saturation%` | PlaceholderAPI | Food saturation in points |
| `%ecocore_level%` | PlaceholderAPI | Current experience level |
| `%ecocore_xp_percent%` | PlaceholderAPI | Whole percent toward the next experience level |
| `%ecocore_playtime_seconds%` | PlaceholderAPI | Playtime in whole seconds from Minecraft statistics |
| `%ecocore_playtime_hours%` | PlaceholderAPI | Playtime in whole hours |
| `%ecocore_playtime%` | PlaceholderAPI | Playtime as days, hours and minutes |
| `%ecocore_deaths%` | PlaceholderAPI | Total recorded deaths |
| `%ecocore_kills%` | PlaceholderAPI | Recorded player kills |
| `%ecocore_mob_kills%` | PlaceholderAPI | Recorded mob kills |
| `%ecocore_kdr%` | PlaceholderAPI | Player kills divided by deaths, counting zero deaths as one |
| `%ecocore_jumps%` | PlaceholderAPI | Recorded jumps |
| `%ecocore_walk_km%` | PlaceholderAPI | Distance walked in kilometers, rounded to two decimals |
| `%ecocore_sprint_km%` | PlaceholderAPI | Distance sprinted in kilometers, rounded to two decimals |

[Back to setup](README.md) · [All plugins by nob_boy](https://github.com/nobboym)
