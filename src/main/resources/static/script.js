document.addEventListener('DOMContentLoaded', () => {
    // DOM Elements
    const actionBtn = document.getElementById('widget-action-btn');
    const dot = document.querySelector('.widget-dot');
    const odoEl = document.getElementById('widget-odo');
    const fuelEl = document.getElementById('widget-fuel');
    const rangeEl = document.getElementById('widget-range');
    const mileageEl = document.getElementById('widget-mileage');
    const bikeNameEl = document.getElementById('bike-name');

    const simFuelBtn = document.getElementById('sim-fuel-btn');
    const simRideBtn = document.getElementById('sim-ride-btn');

    // State Variables
    let isRiding = false;
    let odometer = 2670.0;
    let fuelLevel = 100;
    let estRange = 288;
    let mileage = 24.0;
    let rideInterval = null;

    function applyTelemetryState(data) {
        if (!data) return;
        odometer = Number(data.odometerKm ?? odometer);
        fuelLevel = Number(data.fuelLevel ?? fuelLevel);
        estRange = Number(data.estRangeKm ?? estRange);
        mileage = Number(data.mileageKmpl ?? mileage);
        if (bikeNameEl && data.bikeName) {
            bikeNameEl.textContent = data.bikeName;
        }
        isRiding = Boolean(data.riding);
        updateHUD();
    }

    function syncRideButtonAppearance() {
        if (isRiding) {
            actionBtn.textContent = 'Stop Session';
            actionBtn.style.background = 'var(--secondary)';
            actionBtn.style.color = '#fff';
            dot.style.background = 'var(--secondary)';
        } else {
            actionBtn.textContent = 'Start Ride';
            actionBtn.style.background = 'var(--primary)';
            actionBtn.style.color = '#000';
            dot.style.background = 'var(--primary)';
        }
    }

    function updateHUD() {
        odoEl.textContent = `${odometer.toFixed(1)} km`;
        fuelEl.textContent = `${fuelLevel}%`;
        rangeEl.textContent = `${estRange} km`;
        mileageEl.textContent = `${mileage.toFixed(1)} km/L`;

        if (fuelLevel > 50) {
            fuelEl.style.color = 'var(--primary)';
        } else if (fuelLevel > 20) {
            fuelEl.style.color = '#ffcc00';
        } else {
            fuelEl.style.color = 'var(--secondary)';
        }
        syncRideButtonAppearance();
    }

    async function apiPost(url, body = null) {
        const options = { method: 'POST', headers: {} };
        if (body !== null) {
            options.headers['Content-Type'] = 'application/json';
            options.body = JSON.stringify(body);
        }
        const res = await fetch(url, options);
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        return res.json();
    }

    async function loadInitialState() {
        try {
            const res = await fetch('/api/telemetry');
            if (res.ok) {
                const state = await res.json();
                applyTelemetryState(state);
                if (state.riding) {
                    beginRideLoop();
                }
            }
        } catch (err) {
            updateHUD();
        }

        try {
            const gRes = await fetch('/api/garage');
            if (gRes.ok) {
                const components = await gRes.json();
                components.forEach(c => {
                    const card = document.querySelector(`.comp-card[data-component="${c.componentKey}"]`);
                    if (!card) return;
                    const fillBar = card.querySelector('.comp-progress-fill');
                    const lifeText = card.querySelector('.life-text');
                    const subtitle = card.querySelector('.comp-subtitle');
                    const btn = card.querySelector('.btn-serviced');
                    if (fillBar) {
                        fillBar.style.width = `${c.lifePercent}%`;
                        fillBar.style.backgroundColor = c.lifePercent <= 0 ? 'var(--secondary)' : 'var(--primary)';
                    }
                    if (subtitle) {
                        subtitle.innerHTML = `${c.kmSinceService} km since service • <span class="life-text">${c.lifePercent}% life</span>`;
                    } else if (lifeText) {
                        lifeText.textContent = `${c.lifePercent}% life`;
                    }
                    if (btn && c.lifePercent > 0) {
                        btn.classList.remove('warning');
                    }
                });
            }
        } catch (err) {
            // Keep static DOM defaults if API unavailable
        }
    }

    function beginRideLoop() {
        if (rideInterval) clearInterval(rideInterval);
        rideInterval = setInterval(async () => {
            try {
                const updated = await apiPost('/api/telemetry/tick');
                applyTelemetryState(updated);
                if (!updated.riding && updated.fuelLevel <= 0) {
                    stopSimulatedRide(false);
                    alert('Fuel empty! Refuel to start riding again.');
                }
            } catch (err) {
                if (fuelLevel <= 0) {
                    stopSimulatedRide(false);
                    alert('Fuel empty! Refuel to start riding again.');
                    return;
                }
                odometer += 0.2;
                if (Math.random() > 0.5) {
                    fuelLevel = Math.max(0, fuelLevel - 1);
                }
                mileage = 23.5 + Math.random() * 1.5;
                estRange = Math.max(0, Math.round((fuelLevel / 100) * 288 * (mileage / 24.0)));
                updateHUD();
            }
        }, 1000);
    }

    async function startSimulatedRide() {
        isRiding = true;
        syncRideButtonAppearance();
        try {
            const state = await apiPost('/api/telemetry/ride/toggle?riding=true');
            applyTelemetryState(state);
        } catch (err) {
            // fallback local loop
        }
        beginRideLoop();
    }

    async function stopSimulatedRide(notifyServer = true) {
        isRiding = false;
        if (rideInterval) {
            clearInterval(rideInterval);
            rideInterval = null;
        }
        syncRideButtonAppearance();
        if (notifyServer) {
            try {
                const state = await apiPost('/api/telemetry/ride/toggle?riding=false');
                applyTelemetryState(state);
            } catch (err) {
                // ignore offline
            }
        }
    }

    // Event Listeners
    actionBtn.addEventListener('click', () => {
        if (isRiding) {
            stopSimulatedRide();
        } else {
            if (fuelLevel <= 0) {
                alert('Fuel empty! Refuel to start riding.');
                return;
            }
            startSimulatedRide();
        }
    });

    simFuelBtn.addEventListener('click', async () => {
        try {
            const state = await apiPost('/api/telemetry/refuel');
            applyTelemetryState(state);
        } catch (err) {
            fuelLevel = 100;
            estRange = 288;
            mileage = 24.0;
            updateHUD();
        }
        simFuelBtn.style.background = 'var(--primary)';
        simFuelBtn.style.color = '#000';
        setTimeout(() => {
            simFuelBtn.style.background = 'var(--surface-elevated)';
            simFuelBtn.style.color = 'var(--text)';
        }, 300);
    });

    simRideBtn.addEventListener('click', () => {
        if (isRiding) {
            stopSimulatedRide();
        } else {
            startSimulatedRide();
        }
    });

    // Beta signup form
    const betaForm = document.getElementById('beta-form');
    const betaSuccess = document.getElementById('beta-success');
    if (betaForm) {
        betaForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const emailInput = betaForm.querySelector('.beta-input');
            if (emailInput && emailInput.value) {
                try {
                    const res = await apiPost('/api/beta', { email: emailInput.value });
                    if (betaSuccess && res.message) {
                        betaSuccess.textContent = `✓ ${res.message} (Waitlist #${res.totalSignups})`;
                    }
                } catch (err) {
                    // Preserve smooth visual feedback
                }
                betaForm.style.transition = 'opacity 0.3s';
                betaForm.style.opacity = '0';
                setTimeout(() => {
                    betaForm.style.display = 'none';
                    betaSuccess.style.display = 'block';
                    betaSuccess.style.opacity = '0';
                    betaSuccess.style.transition = 'opacity 0.3s';
                    setTimeout(() => {
                        betaSuccess.style.opacity = '1';
                    }, 50);
                }, 300);
            }
        });
    }

    // Interactive Features Menu Switcher
    const menuItems = document.querySelectorAll('.menu-item');
    const simViews = document.querySelectorAll('.sim-view');

    menuItems.forEach(item => {
        item.addEventListener('click', () => {
            const targetViewId = `view-${item.getAttribute('data-view')}`;
            menuItems.forEach(mi => mi.classList.remove('active'));
            item.classList.add('active');
            simViews.forEach(view => {
                if (view.id === targetViewId) {
                    view.classList.add('active');
                } else {
                    view.classList.remove('active');
                }
            });
        });
    });

    // Bike Garage Interactive Serviced Buttons
    const servicedButtons = document.querySelectorAll('.btn-serviced');
    servicedButtons.forEach(btn => {
        btn.addEventListener('click', async () => {
            const card = btn.closest('.comp-card');
            if (!card) return;
            const key = card.getAttribute('data-component');
            try {
                if (key) {
                    await apiPost(`/api/garage/${encodeURIComponent(key)}/service`);
                }
            } catch (err) {
                // ignore offline
            }

            const fillBar = card.querySelector('.comp-progress-fill');
            const subtitle = card.querySelector('.comp-subtitle');

            if (fillBar) {
                fillBar.style.width = '100%';
                fillBar.style.backgroundColor = 'var(--primary)';
            }
            if (subtitle) {
                subtitle.innerHTML = '0 km since service • <span class="life-text">100% life</span>';
            }

            const originalText = btn.textContent;
            btn.textContent = 'Done ✓';
            btn.style.background = '#28a745';
            btn.style.color = '#fff';
            btn.disabled = true;

            setTimeout(() => {
                btn.textContent = originalText;
                btn.style.background = '';
                btn.style.color = '';
                btn.disabled = false;
                btn.classList.remove('warning');
            }, 1500);
        });
    });

    // Route Planner Interactive Start Ride
    const simStartRideBtn = document.getElementById('sim-start-ride-btn');
    if (simStartRideBtn) {
        let simRiding = false;
        simStartRideBtn.addEventListener('click', () => {
            simRiding = !simRiding;
            const btnTitle = simStartRideBtn.querySelector('.btn-title');
            const btnDesc = simStartRideBtn.querySelector('.btn-desc');
            const playIcon = simStartRideBtn.querySelector('.play-icon');

            if (simRiding) {
                simStartRideBtn.classList.add('riding');
                if (btnTitle) btnTitle.textContent = 'ONGOING RIDE';
                if (btnDesc) btnDesc.textContent = 'Tracking route • 18 km/h';
                if (playIcon) playIcon.textContent = '■';
            } else {
                simStartRideBtn.classList.remove('riding');
                if (btnTitle) btnTitle.textContent = 'START RIDE';
                if (btnDesc) btnDesc.textContent = 'Free ride • GPS tracking';
                if (playIcon) playIcon.textContent = '▶';
            }
        });
    }

    // Intersection Observer for Scroll-Driven Animations
    const revealElements = document.querySelectorAll('[class*="reveal-"]');
    const revealObserver = new IntersectionObserver((entries, observer) => {
        entries.forEach(entry => {
            if (entry.isIntersecting) {
                entry.target.classList.add('active');
                observer.unobserve(entry.target);
            }
        });
    }, {
        threshold: 0.15,
        rootMargin: '0px 0px -50px 0px'
    });

    revealElements.forEach(el => {
        el.classList.add('reveal');
        revealObserver.observe(el);
    });

    // Initialize HUD view
    loadInitialState();
});
