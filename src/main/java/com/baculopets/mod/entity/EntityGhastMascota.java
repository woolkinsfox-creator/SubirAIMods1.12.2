    @Override
    public void travel(float strafe, float vertical, float forward) {
        if (this.getLeashed()) {
            this.motionX = 0.0D;
            this.motionY = 0.0D;
            this.motionZ = 0.0D;
            return;
        }

        Entity piloto = this.getControllingPassenger();
        if (this.isBeingRidden() && piloto instanceof EntityPlayer && this.tieneMontura()) {
            EntityPlayer player = (EntityPlayer) piloto;
            this.rotationYaw = player.rotationYaw;
            this.prevRotationYaw = this.rotationYaw;
            this.rotationPitch = player.rotationPitch * 0.5F;
            this.setRotation(this.rotationYaw, this.rotationPitch);
            this.renderYawOffset = this.rotationYaw;
            this.rotationYawHead = this.rotationYaw;

            float fStrafe = player.moveStrafing * 0.5F;
            float fForward = player.moveForward;
            if (fForward <= 0.0F) fForward *= 0.5F;

            // Subir con Espacio (detectando salto) o subir/bajar mirando hacia arriba/abajo mientras avanzas
            boolean saltando = false;
            try {
                saltando = net.minecraftforge.fml.relauncher.ReflectionHelper.getPrivateValue(EntityLivingBase.class, player, "isJumping", "field_70703_bu");
            } catch (Exception ignored) {}

            double subiendo = 0.0D;
            if (saltando) {
                subiendo = 0.35D;
            } else if (fForward > 0.0F) {
                subiendo = -Math.sin(player.rotationPitch * 0.017453292F) * 0.35D;
            }

            this.motionY = subiendo;
            this.jumpMovementFactor = 0.08F;
            super.travel(fStrafe, 0.0F, fForward);
            this.motionX *= 0.91D;
            this.motionY *= 0.91D;
            this.motionZ *= 0.91D;
            return;
        }

        // Si no hay nadie montado, flota quieto sin caer ni irse lejos
        this.motionX *= 0.8D;
        this.motionY *= 0.8D;
        this.motionZ *= 0.8D;
    }
